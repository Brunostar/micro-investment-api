package com.microinvest.api.web.dto;

import com.microinvest.api.domain.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        Long id,
        TransactionType type,
        BigDecimal amount,
        BigDecimal purchaseAmount,
        BigDecimal roundUpAmount,
        BigDecimal taxWithheld,
        BigDecimal grossWithdrawal,
        BigDecimal netToUser,
        String description,
        UUID correlationId,
        Instant createdAt
) {}
