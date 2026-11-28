package com.bank.dto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AccountRequest(@NotBlank(message = "Account holder is required")
                             @Size(max = 100)
                             String accountHolder,
                             @NotBlank(message = "Account Number is required")
                             @Size(max = 30)
                             String accountNumber,
                             @NotNull(message = "Balance is require")
                             @DecimalMin(value = "0.00", message = "Balance cannot be negative")
                             BigDecimal balance) {

}
