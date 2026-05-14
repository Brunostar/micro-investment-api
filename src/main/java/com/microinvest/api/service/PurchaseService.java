package com.microinvest.api.service;

import com.microinvest.api.domain.AccountTransaction;
import com.microinvest.api.domain.AppUser;
import com.microinvest.api.domain.InvestmentAccount;
import com.microinvest.api.domain.TransactionType;
import com.microinvest.api.repository.AccountTransactionRepository;
import com.microinvest.api.repository.AppUserRepository;
import com.microinvest.api.repository.InvestmentAccountRepository;
import com.microinvest.api.web.dto.RecordPurchaseRequest;
import com.microinvest.api.web.dto.RecordPurchaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseService {

    private final AppUserRepository appUserRepository;
    private final InvestmentAccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;
    private final RoundUpCalculator roundUpCalculator;

    /**
     * Records an external purchase and, when round-up is positive, moves funds from the simulated
     * funding wallet into the user's default investment account. User and default account rows are
     * locked for update to serialize concurrent round-ups for the same user.
     */
    @Transactional(rollbackFor = Exception.class)
    public RecordPurchaseResponse recordPurchase(Long userId, RecordPurchaseRequest request) {
        AppUser user = appUserRepository.findByIdForUpdate(userId).orElseThrow(() -> new NotFoundException("User not found"));
        InvestmentAccount account = accountRepository
                .findDefaultByUserIdForUpdate(userId)
                .orElseThrow(() -> new BusinessRuleException("No default investment account is configured for this user"));

        if (!account.isActive()) {
            throw new BusinessRuleException("Default investment account is inactive");
        }
        if (!account.getUser().getId().equals(userId)) {
            throw new BusinessRuleException("Account ownership mismatch");
        }

        BigDecimal purchaseAmount = request.purchaseAmount().stripTrailingZeros();
        BigDecimal roundUp = roundUpCalculator.spareChange(purchaseAmount);
        UUID correlationId = UUID.randomUUID();

        if (roundUp.signum() > 0) {
            if (user.getFundingBalance().compareTo(roundUp) < 0) {
                throw new BusinessRuleException("Insufficient simulated funding balance for this round-up");
            }
            user.setFundingBalance(user.getFundingBalance().subtract(roundUp));
            account.setBalance(account.getBalance().add(roundUp));
            appUserRepository.save(user);
            accountRepository.save(account);
        }

        transactionRepository.save(
                new AccountTransaction(
                        account,
                        TransactionType.PURCHASE_RECORD,
                        BigDecimal.ZERO,
                        purchaseAmount,
                        roundUp,
                        null,
                        null,
                        null,
                        request.description(),
                        correlationId));

        if (roundUp.signum() > 0) {
            transactionRepository.save(
                    new AccountTransaction(
                            account,
                            TransactionType.ROUND_UP_INVESTMENT,
                            roundUp,
                            null,
                            roundUp,
                            null,
                            null,
                            null,
                            request.description(),
                            correlationId));
        }

        return new RecordPurchaseResponse(
                correlationId,
                purchaseAmount,
                roundUp,
                account.getBalance(),
                user.getFundingBalance());
    }
}
