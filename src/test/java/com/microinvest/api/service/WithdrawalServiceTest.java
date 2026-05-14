package com.microinvest.api.service;

import com.microinvest.api.domain.AppUser;
import com.microinvest.api.domain.InvestmentAccount;
import com.microinvest.api.repository.AccountTransactionRepository;
import com.microinvest.api.repository.InvestmentAccountRepository;
import com.microinvest.api.web.dto.WithdrawalRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WithdrawalServiceTest {

    @Mock
    private InvestmentAccountRepository accountRepository;

    @Mock
    private AccountTransactionRepository transactionRepository;

    @InjectMocks
    private WithdrawalService withdrawalService;

    @BeforeEach
    void setTaxRate() {
        ReflectionTestUtils.setField(withdrawalService, "withdrawalTaxRate", new BigDecimal("0.15"));
    }

    @Test
    void withdrawAppliesTaxAndPersistsLedger() {
        var user = new AppUser("u@x.com", "U", new BigDecimal("100"));
        ReflectionTestUtils.setField(user, "id", 1L);
        var account = new InvestmentAccount(user, "Main", true);
        ReflectionTestUtils.setField(account, "id", 9L);
        account.setBalance(new BigDecimal("100.0000"));

        when(accountRepository.findByIdForUpdate(9L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = withdrawalService.withdraw(9L, new WithdrawalRequest(new BigDecimal("100.0000")));

        assertThat(response.grossAmount()).isEqualByComparingTo("100.0000");
        assertThat(response.taxWithheld()).isEqualByComparingTo("15.0000");
        assertThat(response.netToUser()).isEqualByComparingTo("85.0000");
        assertThat(response.newAccountBalance()).isEqualByComparingTo("0.0000");
        assertThat(account.getBalance()).isEqualByComparingTo("0.0000");

        var captor = ArgumentCaptor.forClass(com.microinvest.api.domain.AccountTransaction.class);
        verify(transactionRepository).save(captor.capture());
        var tx = captor.getValue();
        assertThat(tx.getAmount()).isEqualByComparingTo("-100.0000");
        assertThat(tx.getTaxWithheld()).isEqualByComparingTo("15.0000");
    }

    @Test
    void rejectsInsufficientBalance() {
        var user = new AppUser("u@x.com", "U", new BigDecimal("0"));
        var account = new InvestmentAccount(user, "Main", true);
        account.setBalance(new BigDecimal("10.0000"));
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(account));

        assertThatThrownBy(() -> withdrawalService.withdraw(1L, new WithdrawalRequest(new BigDecimal("20"))))
                .isInstanceOf(BusinessRuleException.class);
    }
}
