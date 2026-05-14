package com.microinvest.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "account_transactions")
@Getter
@Setter
@NoArgsConstructor
public class AccountTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private InvestmentAccount account;

    @Enumerated(EnumType.STRING)
    @Column(name = "tx_type", nullable = false, length = 40)
    private TransactionType txType;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "purchase_amount", precision = 19, scale = 4)
    private BigDecimal purchaseAmount;

    @Column(name = "round_up_amount", precision = 19, scale = 4)
    private BigDecimal roundUpAmount;

    @Column(name = "tax_withheld", precision = 19, scale = 4)
    private BigDecimal taxWithheld;

    @Column(name = "gross_withdrawal", precision = 19, scale = 4)
    private BigDecimal grossWithdrawal;

    @Column(name = "net_to_user", precision = 19, scale = 4)
    private BigDecimal netToUser;

    @Column(length = 512)
    private String description;

    @Column(name = "correlation_id", nullable = false)
    private UUID correlationId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public AccountTransaction(
            InvestmentAccount account,
            TransactionType txType,
            BigDecimal amount,
            BigDecimal purchaseAmount,
            BigDecimal roundUpAmount,
            BigDecimal taxWithheld,
            BigDecimal grossWithdrawal,
            BigDecimal netToUser,
            String description,
            UUID correlationId) {
        this.account = account;
        this.txType = txType;
        this.amount = amount;
        this.purchaseAmount = purchaseAmount;
        this.roundUpAmount = roundUpAmount;
        this.taxWithheld = taxWithheld;
        this.grossWithdrawal = grossWithdrawal;
        this.netToUser = netToUser;
        this.description = description;
        this.correlationId = correlationId;
        this.createdAt = Instant.now();
    }
}
