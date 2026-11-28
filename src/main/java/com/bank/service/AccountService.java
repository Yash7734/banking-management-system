package com.bank.service;

import com.bank.dto.*;
import com.bank.entity.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AccountService {
    AccountResponse getAccount(Long id);

    AccountResponse createAccount(AccountRequest request);

    AccountResponse updateAccount(Long id, AccountUpdateRequest request);

    AccountResponse deposit(Long accountId, DepositRequest request);

    AccountResponse withdraw(Long accountId, WithdrawalRequest request);

    AccountResponse closeAccount(Long accountId);

    Page<AccountResponse> getAllAccounts(String accountHolder,
                                         AccountStatus status,
                                         String accountNumber,
                                         Pageable pageable);
}
