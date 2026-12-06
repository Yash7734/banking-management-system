package com.bank.service.impl;

import com.bank.dto.*;
import com.bank.entity.Account;
import com.bank.entity.AccountStatus;
import com.bank.entity.AccountTransaction;
import com.bank.entity.TransactionType;
import com.bank.exception.AccountNotFoundException;
import com.bank.repository.AccountRepository;
import com.bank.repository.AccountTransactionRepository;
import com.bank.service.AccountService;
import com.bank.service.IdempotencyService;
import com.bank.specification.AccountSpecification;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final AccountTransactionRepository accountTransactionRepository;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    public AccountServiceImpl(AccountRepository accountRepository,
                              AccountTransactionRepository accountTransactionRepository,
                              IdempotencyService idempotencyService,
                              ObjectMapper objectMapper) {
        this.accountRepository =accountRepository;
        this.accountTransactionRepository = accountTransactionRepository;
        this.idempotencyService = idempotencyService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return new AccountResponse(account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus(),
                account.getVersion());
    }

    @Override
    public AccountResponse createAccount(AccountRequest request) {
        Account account = Account.open(request.accountHolder(), request.accountNumber(), request.balance());
        Account savedAccount = accountRepository.save(account);
        return new AccountResponse(savedAccount.getId(),
                savedAccount.getAccountHolder(),
                savedAccount.getBalance(),
                savedAccount.getStatus(),
                savedAccount.getVersion());
    }

    @Override
    @Transactional
    public AccountResponse updateAccount(Long id, AccountUpdateRequest request) {
        // Step 1: Fetch account from database
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        // Step 2: Check optimistic locking version
        if (!account.getVersion().equals(request.version())) {
            throw new OptimisticLockingFailureException("Account was modified by another transaction. "
                    + "Please fetch the latest account and retry");
        }
        // Step 3: Update account details
        account.setAccountHolder(request.accountHolder());
        account.setAccountNumber(request.accountNumber());
        Account updatedAccount = accountRepository.saveAndFlush(account);
        return new AccountResponse(
                updatedAccount.getId(),
                updatedAccount.getAccountHolder(),
                updatedAccount.getBalance(),
                updatedAccount.getStatus(),
                updatedAccount.getVersion());
    }

    @Override
    @Transactional
    public AccountResponse deposit(Long accountId, DepositRequest request, String idempotencyKey) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        BigDecimal balanceBefore = account.getBalance();
        account.deposit(request.amount());
        BigDecimal balanceAfter = account.getBalance();
        AccountTransaction transaction = AccountTransaction.create(account,
                TransactionType.DEPOSIT,
                request.amount(),
                balanceBefore,
                balanceAfter);
        accountTransactionRepository.save(transaction);
        AccountResponse response = new AccountResponse(account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus(),
                account.getVersion());
        try {
            String responseBody = objectMapper.writeValueAsString(response);
            idempotencyService.complete(idempotencyKey, responseBody, HttpStatus.OK.value());
        } catch (JacksonException ex) {
            throw new IllegalStateException("Failed to serialize deposit response", ex);
        }
        return response;
    }

    @Override
    @Transactional
    public AccountResponse withdraw(Long accountId, WithdrawalRequest request, String idempotencyKey) {
        // 1. Fetch account with Pessimistic write lock
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        // 2. Capture balance before withdrawal
        BigDecimal balanceBefore = account.getBalance();
        // 3. Perform Withdrawal
        account.withdraw(request.amount());
        // 4. Capture Balance after withdrawal
        BigDecimal balanceAfter = account.getBalance();
        // 5. Create Transaction History record
        AccountTransaction transaction = AccountTransaction.create(account,
                TransactionType.WITHDRAWAL,
                request.amount(),
                balanceBefore,
                balanceAfter);
        // 6. Persist Transaction History
        accountTransactionRepository.save(transaction);
        // 7. Prepare API response
        AccountResponse response = new AccountResponse(
                account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus(),
                account.getVersion());
        // 8. Serialize response for idempotency record
        try {
            String responseBody = objectMapper.writeValueAsString(response);
            // 9. Mark Idempotency request as completed
            idempotencyService.complete(idempotencyKey, responseBody, HttpStatus.OK.value());
        } catch (JacksonException ex) {
            throw new IllegalStateException("Failed to Serialize withdrawal response", ex);
        }
        // 10. Return Response
        return response;
    }

    @Override
    @Transactional
    public AccountResponse closeAccount(Long accountId) {
        // 1. Find Account
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        // 2. Apply Business Logic
        account.closeAccount();
        // 3. Save updated account
        Account closedAccount = accountRepository.save(account);
        // 4. Return Response
        return new AccountResponse(closedAccount.getId(),
                closedAccount.getAccountHolder(),
                closedAccount.getBalance(),
                closedAccount.getStatus(),
                closedAccount.getVersion());
    }

    @Override
    public Page<AccountResponse> getAllAccounts(String accountHolder, AccountStatus status, String accountNumber,Pageable pageable) {
        Specification<Account> specification = AccountSpecification.withFilters(accountHolder, status, accountNumber);

        Page<Account> accounts = accountRepository.findAll(specification, pageable);
        return accounts.map(account -> new AccountResponse(
                account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus(),
                account.getVersion()
        ));
    }

    @Override
    public Page<TransactionResponse> getAccountTransactions(Long accountId, Pageable pageable) {
        // 1. Verify account exists
        accountRepository.findById(accountId).
                orElseThrow(() -> new AccountNotFoundException(accountId));
        // 2. Fetch Paginated Transactions for account
        Page<AccountTransaction> transactions = accountTransactionRepository.findByAccountId(accountId, pageable);
        // 3. Convert entity objects into DTOs
        return transactions.map(transaction -> new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceBefore(),
                transaction.getBalanceAfter(),
                transaction.getTransactionTime()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountTransactionSummaryResponse getTransactionSummary(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return accountTransactionRepository.getTransactionSummaryByAccountId(
                accountId,
                TransactionType.DEPOSIT,
                TransactionType.WITHDRAWAL)
                .orElseThrow(() -> new IllegalStateException("No transactions found for account id: "+ accountId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAccountTransactionsByDateRange(Long accountId,
                                                                       LocalDateTime from,
                                                                       LocalDateTime to,
                                                                       Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Invalid transaction date range");
        }
        Page<AccountTransaction> transactions = accountTransactionRepository.findTransactionsByAccountAndDateRange(
                accountId,
                from,
                to,
                pageable);
        return transactions.map(transaction -> new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionReference(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalanceBefore(),
                transaction.getBalanceAfter(),
                transaction.getTransactionTime()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DailyTransactionSummary> getDailyTransactionSummary(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return accountTransactionRepository.findDailyTransactionSummary(accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AccountTransactionAnalysis> getAccountTransactionAnalysis(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        return accountTransactionRepository.findAccountTransactionAnalysis(accountId);
    }
}
