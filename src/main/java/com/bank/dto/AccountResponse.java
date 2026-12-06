package com.bank.dto;

import com.bank.entity.AccountStatus;

import java.math.BigDecimal;

public record AccountResponse(
        Long accountId,
        String accountHolder,
        BigDecimal balance,
        AccountStatus status,
        Long version) {
}
