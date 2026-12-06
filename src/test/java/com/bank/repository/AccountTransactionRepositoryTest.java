package com.bank.repository;

import com.bank.entity.Account;
import com.bank.entity.AccountTransaction;
import com.bank.entity.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

@DataJpaTest
public class AccountTransactionRepositoryTest {
    @Autowired
    private AccountTransactionRepository transactionRepository;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    JdbcTemplate jdbcTemplate;

    @Test
    void shouldFetchRecentTransactionsByAccountId() {
        Account account =Account.open(
                "JPQL Test",
                "JPQL1001",
                new BigDecimal("1000")
        );
        account = accountRepository.save(account);
        AccountTransaction txn1 = transactionRepository.save(AccountTransaction.create(
                account,
                TransactionType.DEPOSIT,
                new BigDecimal("500"),
                new BigDecimal("1000"),
                new BigDecimal("1500"))
        );
        AccountTransaction txn2 = transactionRepository.save(AccountTransaction.create(
                account,
                TransactionType.WITHDRAWAL,
                new BigDecimal("200"),
                new BigDecimal("1500"),
                new BigDecimal("1300"))
        );
        AccountTransaction txn3 = transactionRepository.save(AccountTransaction.create(
                account,
                TransactionType.DEPOSIT,
                new BigDecimal("300"),
                new BigDecimal("1300"),
                new BigDecimal("1600"))
        );
        // Assign deterministic timestamps for ordering verification
        jdbcTemplate.update("UPDATE account_transactions " +
                "SET transaction_time = ? WHERE id = ?",
                Timestamp.valueOf("2026-12-01 10:00:00"), txn1.getId());
        jdbcTemplate.update("UPDATE account_transactions " +
                        "SET transaction_time = ? WHERE id = ?",
                Timestamp.valueOf("2026-12-02 10:00:00"), txn2.getId());
        jdbcTemplate.update("UPDATE account_transactions " +
                        "SET transaction_time = ? WHERE id = ?",
                Timestamp.valueOf("2026-12-03 10:00:00"), txn3.getId());
        List<AccountTransaction> result = transactionRepository.findRecentTransactions(account.getId());
        assertEquals(3, result.size());
        assertEquals(txn3.getId(), result.get(0).getId());
        assertEquals(txn2.getId(), result.get(1).getId());
        assertEquals(txn1.getId(), result.get(2).getId());
        long count = transactionRepository.countTransactionsByAccountId(account.getId());
        assertEquals(3, count);
    }
}
