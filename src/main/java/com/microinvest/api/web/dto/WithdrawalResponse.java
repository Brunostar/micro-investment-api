package com.microinvest.api.web.dto;

import java.math.BigDecimal;

public record WithdrawalResponse(
        BigDecimal grossAmount,
        BigDecimal taxWithheld,
        BigDecimal netToUser,
        BigDecimal newAccountBalance
) {}
