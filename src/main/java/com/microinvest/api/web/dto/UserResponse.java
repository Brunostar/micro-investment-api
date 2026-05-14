package com.microinvest.api.web.dto;

import java.math.BigDecimal;

public record UserResponse(Long id, String email, String name, BigDecimal fundingBalance) {}
