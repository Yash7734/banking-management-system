package com.bank.entity;

import com.bank.exception.AccountClosureNotAllowedException;
import com.bank.exception.AccountNotActiveException;
import com.bank.exception.InsufficientBalanceException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EntityListeners(AuditingEntityListener.class)
@Entity
@Table(name = "accounts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_account_number", columnNames = "account_number")
},
check = @CheckConstraint(name = "chk_account_balance", constraint = "balance >= 0"))
@Getter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @Setter
    @Column(name = "account_number", nullable = false, length = 20)
    private String accountNumber;

    @Setter
    @Column(name = "account_holder", nullable = false, length = 100)
    private String accountHolder;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    protected Account() {
    }

    protected void onCreate() {
        if (status == null) {
            status = AccountStatus.ACTIVE;
        }
        if (balance == null) {
            balance = BigDecimal.ZERO;
        }
    }

    public static Account open(String accountHolder, String accountNumber, BigDecimal initialBalance) {
        Account account = new Account();
        account.accountHolder = accountHolder;
        account.accountNumber = accountNumber;
        account.balance = initialBalance;
        account.status = AccountStatus.ACTIVE;
        return account;
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero");
        }
        if (this.status != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException("Deposit is allowed only for active accounts");
        }
        if (this.balance == null) {
            throw new IllegalStateException("Account balance is not initialized");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <=0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero");
        }
        if (this.status != AccountStatus.ACTIVE) {
            throw new AccountNotActiveException("Withdrawal is allowed only for active accounts");
        }
        if (this.balance == null) {
            throw new IllegalStateException("Account balance is not initialized");
        }
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient account balance");
        }
        this.balance = this.balance.subtract(amount);
    }

    public void closeAccount() {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Account is already closed");
        }
        if (this.balance.compareTo(BigDecimal.ZERO) > 0) {
            throw new AccountClosureNotAllowedException("Account cannot be closed while balance is available");
        }
        this.status = AccountStatus.CLOSED;
    }

}
