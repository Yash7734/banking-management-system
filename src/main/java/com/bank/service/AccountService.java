package com.bank.service;

import com.bank.dto.*;
import com.bank.entity.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AccountService {
    AccountResponse getAccount(Long id);

    AccountResponse createAccount(AccountRequest request);

    AccountResponse updateAccount(Long id, AccountUpdateRequest request);

    AccountResponse deposit(Long accountId, DepositRequest request, String idempotencyKey);

    AccountResponse withdraw(Long accountId, WithdrawalRequest request, String idempotencyKey);

    AccountResponse closeAccount(Long accountId);

    Page<AccountResponse> getAllAccounts(String accountHolder,
                                         AccountStatus status,
                                         String accountNumber,
                                         Pageable pageable);

    Page<TransactionResponse> getAccountTransactions(Long accountId, Pageable pageable);

    AccountTransactionSummaryResponse getTransactionSummary(Long accountId);

    Page<TransactionResponse> getAccountTransactionsByDateRange(
            Long accountId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );

    List<DailyTransactionSummary> getDailyTransactionSummary(Long accountId);

    Optional<AccountTransactionAnalysis> getAccountTransactionAnalysis(Long accountId);
}
