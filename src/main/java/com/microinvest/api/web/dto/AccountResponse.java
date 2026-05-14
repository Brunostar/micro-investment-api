package com.microinvest.api.web.dto;

import java.math.BigDecimal;

public record AccountResponse(Long id, Long userId, String name, BigDecimal balance, boolean active, boolean defaultAccount) {}
