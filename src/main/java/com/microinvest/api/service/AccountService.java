package com.microinvest.api.service;

import com.microinvest.api.domain.AppUser;
import com.microinvest.api.domain.InvestmentAccount;
import com.microinvest.api.repository.AppUserRepository;
import com.microinvest.api.repository.InvestmentAccountRepository;
import com.microinvest.api.web.dto.AccountResponse;
import com.microinvest.api.web.dto.CreateAccountRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final InvestmentAccountRepository accountRepository;
    private final AppUserRepository appUserRepository;

    @Transactional
    public AccountResponse createAccount(Long userId, CreateAccountRequest request) {
        AppUser user = appUserRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        boolean makeDefault = request.defaultAccount()
                || accountRepository.countByUser_IdAndDefaultAccountTrue(userId) == 0;
        if (makeDefault) {
            accountRepository.clearDefaultFlagsForUser(userId);
        }
        var account = new InvestmentAccount(user, request.name().trim(), makeDefault);
        try {
            account = accountRepository.save(account);
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("An account with this name already exists for the user");
        }
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long accountId) {
        return toResponse(requireAccount(accountId));
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listAccountsForUser(Long userId) {
        appUserRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
        return accountRepository.findByUser_IdOrderByCreatedAtDesc(userId).stream().map(AccountService::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(Long accountId) {
        return requireAccount(accountId).getBalance();
    }

    @Transactional(readOnly = true)
    public InvestmentAccount requireAccount(Long accountId) {
        return accountRepository.findById(accountId).orElseThrow(() -> new NotFoundException("Account not found"));
    }

    static AccountResponse toResponse(InvestmentAccount account) {
        return new AccountResponse(
                account.getId(),
                account.getUser().getId(),
                account.getName(),
                account.getBalance(),
                account.isActive(),
                account.isDefaultAccount());
    }
}
