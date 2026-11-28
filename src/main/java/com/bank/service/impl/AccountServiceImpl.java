package com.bank.service.impl;

import com.bank.dto.*;
import com.bank.entity.Account;
import com.bank.entity.AccountStatus;
import com.bank.exception.AccountNotFoundException;
import com.bank.repository.AccountRepository;
import com.bank.service.AccountService;
import com.bank.specification.AccountSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository =accountRepository;
    }

    @Override
    public AccountResponse getAccount(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        return new AccountResponse(account.getId(), account.getAccountHolder(), account.getBalance(), account.getStatus());
    }

    @Override
    public AccountResponse createAccount(AccountRequest request) {
        Account account = Account.open(request.accountHolder(), request.accountNumber(), request.balance());
        Account savedAccount = accountRepository.save(account);
        return new AccountResponse(savedAccount.getId(),
                savedAccount.getAccountHolder(),
                savedAccount.getBalance(),
                savedAccount.getStatus());
    }

    @Override
    public AccountResponse updateAccount(Long id, AccountUpdateRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
        account.setAccountHolder(request.accountHolder());
        account.setAccountNumber(request.accountNumber());
        Account updateAccount = accountRepository.save(account);
        return  new AccountResponse(updateAccount.getId(),
                updateAccount.getAccountHolder(),
                updateAccount.getBalance(),
                updateAccount.getStatus());
    }

    @Override
    @Transactional
    public AccountResponse deposit(Long accountId, DepositRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.deposit(request.amount());
        return new AccountResponse(account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus());
    }

    @Override
    @Transactional
    public AccountResponse withdraw(Long accountId, WithdrawalRequest request) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
        account.withdraw(request.amount());
        return new AccountResponse(account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus());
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
                closedAccount.getStatus());
    }

    @Override
    public Page<AccountResponse> getAllAccounts(String accountHolder, AccountStatus status, String accountNumber,Pageable pageable) {
        Specification<Account> specification = AccountSpecification.withFilters(accountHolder, status, accountNumber);

        Page<Account> accounts = accountRepository.findAll(specification, pageable);
        return accounts.map(account -> new AccountResponse(
                account.getId(),
                account.getAccountHolder(),
                account.getBalance(),
                account.getStatus()
        ));
    }
}
