package com.microinvest.api.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class RoundUpCalculator {

    /**
     * Spare change to reach the next whole dollar (e.g. 3.50 -> 0.50). Whole-dollar amounts yield zero.
     */
    public BigDecimal spareChange(BigDecimal purchaseAmount) {
        if (purchaseAmount == null || purchaseAmount.signum() <= 0) {
            throw new IllegalArgumentException("purchaseAmount must be positive");
        }
        BigDecimal ceiling = purchaseAmount.setScale(0, RoundingMode.CEILING);
        return ceiling.subtract(purchaseAmount).setScale(4, RoundingMode.HALF_EVEN);
    }
}
