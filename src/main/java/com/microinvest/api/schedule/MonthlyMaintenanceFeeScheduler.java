package com.microinvest.api.schedule;

import com.microinvest.api.repository.InvestmentAccountRepository;
import com.microinvest.api.service.MaintenanceFeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Simulated flat maintenance fee on the first day of each month (UTC).
 */
@Component
@RequiredArgsConstructor
@Slf4j
@ConditionalOnProperty(name = "microinvest.scheduling.enabled", havingValue = "true")
public class MonthlyMaintenanceFeeScheduler {

    private final InvestmentAccountRepository accountRepository;
    private final MaintenanceFeeService maintenanceFeeService;

    @Scheduled(cron = "0 0 0 1 * *", zone = "UTC")
    public void chargeMonthlyFee() {
        var accounts = accountRepository.findAllByActiveTrue();
        log.info("Running monthly maintenance fee job for {} active accounts", accounts.size());
        for (var account : accounts) {
            try {
                maintenanceFeeService.applyFeeToAccount(account.getId());
            } catch (Exception ex) {
                log.warn("Skipping fee for account {} due to error", account.getId(), ex);
            }
        }
    }
}
