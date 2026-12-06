package com.bank.dto;

import com.bank.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long transactionId,
                                  String transactionReference,
                                  TransactionType type,
                                  BigDecimal amount,
                                  BigDecimal balanceBefore,
                                  BigDecimal balanceAfter,
                                  LocalDateTime transactionTime) {
}
