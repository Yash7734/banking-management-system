package com.bank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccountUpdateRequest(@NotBlank(message = "Account holder is required")
                                   @Size(max = 100, message = "Account Holder cannot exceed 100 characters")
                                   String accountHolder,
                                   @NotBlank(message = " Account number is required")
                                   @Size(max = 20, message = "Account Number cannot exceed 20 characters")
                                   String accountNumber,
                                   @NotNull
                                   Long version) { }
