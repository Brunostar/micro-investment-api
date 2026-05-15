package com.microinvest.api.web;

import com.microinvest.api.service.AccountService;
import com.microinvest.api.service.TransactionHistoryService;
import com.microinvest.api.service.WithdrawalService;
import com.microinvest.api.web.dto.AccountResponse;
import com.microinvest.api.web.dto.BalanceResponse;
import com.microinvest.api.web.dto.CreateAccountRequest;
import com.microinvest.api.web.dto.TransactionResponse;
import com.microinvest.api.web.dto.WithdrawalRequest;
import com.microinvest.api.web.dto.WithdrawalResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AccountController {

    private static final int MAX_PAGE_SIZE = 100;

    private final AccountService accountService;
    private final TransactionHistoryService transactionHistoryService;
    private final WithdrawalService withdrawalService;

    @PostMapping("/users/{userId}/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse createAccount(@PathVariable Long userId, @Valid @RequestBody CreateAccountRequest request) {
        return accountService.createAccount(userId, request);
    }

    @GetMapping("/users/{userId}/accounts")
    public List<AccountResponse> listAccountsForUser(@PathVariable Long userId) {
        return accountService.listAccountsForUser(userId);
    }

    @GetMapping("/accounts/{accountId}")
    public AccountResponse getAccount(@PathVariable Long accountId) {
        return accountService.getAccount(accountId);
    }

    @GetMapping("/accounts/{accountId}/balance")
    public BalanceResponse getBalance(@PathVariable Long accountId) {
        return new BalanceResponse(accountService.getBalance(accountId));
    }

    @GetMapping("/accounts/{accountId}/transactions")
    public Page<TransactionResponse> listTransactions(
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 0);
        var pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return transactionHistoryService.listForAccount(accountId, pageable);
    }

    @PostMapping("/accounts/{accountId}/withdrawals")
    public WithdrawalResponse withdraw(@PathVariable Long accountId, @Valid @RequestBody WithdrawalRequest request) {
        return withdrawalService.withdraw(accountId, request);
    }
}
