package com.microinvest.api.service;

import com.microinvest.api.domain.AccountTransaction;
import com.microinvest.api.repository.AccountTransactionRepository;
import com.microinvest.api.web.dto.TransactionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransactionHistoryService {

    private final AccountTransactionRepository transactionRepository;
    private final AccountService accountService;

    @Transactional(readOnly = true)
    public Page<TransactionResponse> listForAccount(Long accountId, Pageable pageable) {
        accountService.requireAccount(accountId);
        return transactionRepository.findByAccount_IdOrderByCreatedAtDescIdDesc(accountId, pageable).map(this::toDto);
    }

    private TransactionResponse toDto(AccountTransaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getTxType(),
                tx.getAmount(),
                tx.getPurchaseAmount(),
                tx.getRoundUpAmount(),
                tx.getTaxWithheld(),
                tx.getGrossWithdrawal(),
                tx.getNetToUser(),
                tx.getDescription(),
                tx.getCorrelationId(),
                tx.getCreatedAt());
    }
}
