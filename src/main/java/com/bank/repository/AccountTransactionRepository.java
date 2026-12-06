package com.bank.repository;

import com.bank.dto.AccountTransactionAnalysis;
import com.bank.dto.AccountTransactionSummaryResponse;
import com.bank.dto.DailyTransactionSummary;
import com.bank.entity.AccountTransaction;
import com.bank.entity.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {
    Page<AccountTransaction> findByAccountId(Long accountId, Pageable pageable);

    @Query("""
           SELECT t
           FROM AccountTransaction t
           WHERE t.account.id = :accountId
           ORDER BY t.transactionTime DESC
           """)
    List<AccountTransaction> findRecentTransactions(@Param("accountId") Long accountId);

    @Query(value = """
           SELECT COUNT(*)
           FROM account_transactions
           WHERE account_id = :accountId
           """,
            nativeQuery = true)
    long countTransactionsByAccountId(@Param("accountId") Long accountId);

    @Query("""
           SELECT new com.bank.dto.AccountTransactionSummaryResponse(
           t.account.id,
           COUNT(t),
           SUM(CASE WHEN t.type = :depositType
                    THEN t.amount ELSE 0 END),
           SUM(CASE WHEN t.type = :withdrawalType
                    THEN t.amount ELSE 0 END)
           )
           FROM AccountTransaction t
           WHERE t.account.id = :accountId
           GROUP BY t.account.id
          """)
    Optional<AccountTransactionSummaryResponse> getTransactionSummaryByAccountId(@Param("accountId") Long accountId,
                                                                                 @Param("depositType")TransactionType depositType,
                                                                                 @Param("withdrawalType") TransactionType withdrawalType);

    @Query("""
          SELECT t
          FROM AccountTransaction t
          WHERE t.account.id = :accountId
          AND t.transactionTime BETWEEN :from AND :to
          ORDER BY t.transactionTime DESC
          """)
    Page<AccountTransaction> findTransactionsByAccountAndDateRange(@Param("accountId") Long accountId,
                                                                   @Param("from") LocalDateTime from,
                                                                   @Param("to") LocalDateTime to,
                                                                   Pageable pageable);

    @Query(value = """
           SELECT
            CAST(transaction_time AS DATE) AS transactionDate,
            COUNT(*) AS totalTransactions,
            SUM(CASE WHEN type = 'DEPOSIT'
                THEN amount ELSE 0 END) AS totalDeposits,
            SUM(CASE WHEN type = 'WITHDRAWAL'
                THEN amount ELSE 0 END) AS totalWithdrawals
        FROM account_transactions
        WHERE account_id = :accountId
        GROUP BY CAST(transaction_time AS DATE)
        ORDER BY transactionDate DESC
        """, nativeQuery = true)
    List<DailyTransactionSummary> findDailyTransactionSummary(@Param("accountId") Long accountId);

    @Query(value = """
           SELECT
            a.account_number AS accountNumber,
            a.account_holder AS accountHolder,
            COUNT(t.id) AS transactionCount,
            SUM(t.amount) AS totalTransactionAmount
           FROM accounts a
           JOIN account_transactions t
           ON t.account_id = a.id
           WHERE a.id = :accountId
           AND t.amount >= (
           SELECT AVG(t2.amount)
           FROM account_transactions t2
           WHERE t2.account_id = a.id
          )
           GROUP BY
            a.id,
            a.account_number,
            a.account_holder
        """, nativeQuery = true)
    Optional<AccountTransactionAnalysis> findAccountTransactionAnalysis(@Param("accountId") Long accountId);
}
