package com.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface DailyTransactionSummary {
    LocalDate getTransactionDate();

    Long getTotalTransactions();

    BigDecimal getTotalDeposits();

    BigDecimal getTotalWithdrawals();
}
