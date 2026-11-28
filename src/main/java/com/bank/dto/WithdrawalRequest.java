package com.bank.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawalRequest(@NotNull(message = "Withdrwal amount is required")
                                @DecimalMin(value = "0.01", message = "Withdrwal amount must be greater than zero")
                                BigDecimal amount) {
}
