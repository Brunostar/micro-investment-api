package com.microinvest.api.repository;

import com.microinvest.api.domain.AccountTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {

    Page<AccountTransaction> findByAccount_IdOrderByCreatedAtDescIdDesc(Long accountId, Pageable pageable);
}
