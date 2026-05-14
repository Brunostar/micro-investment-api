package com.microinvest.api.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawalRequest(
        @NotNull @DecimalMin(value = "0.01", inclusive = true) @Digits(integer = 15, fraction = 4) BigDecimal amount
) {}
