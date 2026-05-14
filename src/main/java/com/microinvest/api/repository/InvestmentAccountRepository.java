package com.microinvest.api.repository;

import com.microinvest.api.domain.InvestmentAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InvestmentAccountRepository extends JpaRepository<InvestmentAccount, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from InvestmentAccount a join fetch a.user where a.id = :id")
    Optional<InvestmentAccount> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from InvestmentAccount a join fetch a.user where a.user.id = :userId and a.defaultAccount = true")
    Optional<InvestmentAccount> findDefaultByUserIdForUpdate(@Param("userId") Long userId);

    List<InvestmentAccount> findByUser_IdAndActiveTrue(Long userId);

    @Query("select a from InvestmentAccount a where a.active = true")
    List<InvestmentAccount> findAllByActiveTrue();

    long countByUser_IdAndDefaultAccountTrue(Long userId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update InvestmentAccount a set a.defaultAccount = false where a.user.id = :userId")
    void clearDefaultFlagsForUser(@Param("userId") Long userId);
}
