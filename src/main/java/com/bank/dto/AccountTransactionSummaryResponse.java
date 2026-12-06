package com.bank.dto;

import java.math.BigDecimal;

public record AccountTransactionSummaryResponse(
        Long accountId,
        Long totalTransactions,
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals
) {
}
