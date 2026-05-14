package com.microinvest.api.service;

import com.microinvest.api.domain.AccountTransaction;
import com.microinvest.api.domain.InvestmentAccount;
import com.microinvest.api.domain.TransactionType;
import com.microinvest.api.repository.AccountTransactionRepository;
import com.microinvest.api.repository.InvestmentAccountRepository;
import com.microinvest.api.web.dto.WithdrawalRequest;
import com.microinvest.api.web.dto.WithdrawalResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WithdrawalService {

    private final InvestmentAccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    @Value("${microinvest.tax.withdrawal-rate}")
    private BigDecimal withdrawalTaxRate;

    @Transactional(rollbackFor = Exception.class)
    public WithdrawalResponse withdraw(Long accountId, WithdrawalRequest request) {
        InvestmentAccount account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (!account.isActive()) {
            throw new BusinessRuleException("Account is inactive");
        }

        BigDecimal gross = request.amount().stripTrailingZeros();
        if (account.getBalance().compareTo(gross) < 0) {
            throw new BusinessRuleException("Insufficient account balance for withdrawal");
        }

        BigDecimal tax = gross.multiply(withdrawalTaxRate).setScale(4, RoundingMode.HALF_EVEN);
        BigDecimal net = gross.subtract(tax).setScale(4, RoundingMode.HALF_EVEN);
        account.setBalance(account.getBalance().subtract(gross));
        accountRepository.save(account);

        UUID correlationId = UUID.randomUUID();
        transactionRepository.save(
                new AccountTransaction(
                        account,
                        TransactionType.WITHDRAWAL,
                        gross.negate(),
                        null,
                        null,
                        tax,
                        gross,
                        net,
                        "Simulated withdrawal",
                        correlationId));

        return new WithdrawalResponse(gross, tax, net, account.getBalance());
    }
}
