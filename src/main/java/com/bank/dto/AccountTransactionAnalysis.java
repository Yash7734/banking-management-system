package com.bank.dto;

import java.math.BigDecimal;

public interface AccountTransactionAnalysis {
    String getAccountNumber();
    String getAccountHolder();
    Long getTransactionCount();
    BigDecimal getTotalTransactionAmount();
}
