package com.microinvest.api.web.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RecordPurchaseResponse(
        UUID correlationId,
        BigDecimal purchaseAmount,
        BigDecimal roundUpAmount,
        BigDecimal newAccountBalance,
        BigDecimal newFundingBalance
) {}
