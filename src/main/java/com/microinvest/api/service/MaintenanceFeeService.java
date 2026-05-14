package com.microinvest.api.service;

import com.microinvest.api.domain.AccountTransaction;
import com.microinvest.api.domain.InvestmentAccount;
import com.microinvest.api.domain.TransactionType;
import com.microinvest.api.repository.AccountTransactionRepository;
import com.microinvest.api.repository.InvestmentAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MaintenanceFeeService {

    private final InvestmentAccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;

    @Value("${microinvest.fees.monthly-maintenance}")
    private BigDecimal monthlyFee;

    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void applyFeeToAccount(Long accountId) {
        InvestmentAccount account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found"));
        if (!account.isActive()) {
            return;
        }
        if (account.getBalance().compareTo(monthlyFee) < 0) {
            return;
        }
        account.setBalance(account.getBalance().subtract(monthlyFee));
        accountRepository.save(account);
        transactionRepository.save(
                new AccountTransaction(
                        account,
                        TransactionType.MAINTENANCE_FEE,
                        monthlyFee.negate(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        "Monthly maintenance fee",
                        UUID.randomUUID()));
    }
}
