package com.bank.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "account_transactions")
@Getter
public class AccountTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_reference", nullable = false, unique = true)
    private String transactionReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "balance_before", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;

    @Column(name = "balance_after", nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;

    @Column(name = "transaction_time", nullable = false)
    private LocalDateTime transactionTime;

    protected AccountTransaction() {
    }

    private AccountTransaction(Account account,
                               TransactionType type,
                               BigDecimal amount,
                               BigDecimal balanceBefore,
                               BigDecimal balanceAfter) {
        this.transactionReference = UUID.randomUUID().toString();
        this.account = account;
        this.type = type;
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.transactionTime = LocalDateTime.now();
    }

    public static AccountTransaction create(Account account,
                                            TransactionType type,
                                            BigDecimal amount,
                                            BigDecimal balanceBefore,
                                            BigDecimal balanceAfter) {
        return new AccountTransaction(account, type, amount, balanceBefore, balanceAfter);
    }
}
