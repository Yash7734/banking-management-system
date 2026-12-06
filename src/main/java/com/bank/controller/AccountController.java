package com.bank.controller;

import com.bank.dto.*;
import com.bank.entity.AccountStatus;
import com.bank.entity.IdempotencyRecord;
import com.bank.entity.IdempotencyStatus;
import com.bank.exception.AccountClosureNotAllowedException;
import com.bank.exception.AccountNotActiveException;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.service.AccountService;
import com.bank.service.IdempotencyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/accounts")
@Validated
@Tag(name = "Account Management",
description = " APIs for creating, updating, retrieving and managing bank accounts")
public class AccountController {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id",
            "accountHolder",
            "accountNumber",
            "balance",
            "status",
            "createdAt");

    private final AccountService accountService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

     public AccountController(AccountService accountService,
                              IdempotencyService idempotencyService,
                              ObjectMapper objectMapper){
         this.accountService = accountService;
         this.idempotencyService = idempotencyService;
         this.objectMapper = objectMapper;
     }

     @Operation(
             summary = "Get account by ID",
             description = "Fetches Bank account details using the unique account ID")
     @GetMapping("/{id}")
     public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id){
         return ResponseEntity.ok(accountService.getAccount(id));
     }

     @Operation(
             summary = "Create a new Bank account",
             description = "Creates a bank account using the provided account holder, account number and initial balance")
     @PostMapping
     public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
         AccountResponse response = accountService.createAccount(request);
         return ResponseEntity.status(HttpStatus.CREATED).body(response);
     }

     @Operation(summary = "Update bank account",
                description = "Updates the account holder and other permitted account details for an existing bank account")
     @PutMapping("/{id}")
     public ResponseEntity<AccountResponse> updateAccount(@PathVariable Long id,
                                                          @Valid @RequestBody AccountUpdateRequest request) {
         return ResponseEntity.ok(accountService.updateAccount(id, request));
     }

     @Operation(summary = "Deposit money into account",
                description = "Deposits the specified amount into an active bank account and records the transaction")
     @PostMapping("/{id}/deposit")
     public ResponseEntity<AccountResponse> deposit(@PathVariable Long id,
                                                    @RequestHeader("Idempotency-Key") String idempotencyKey,
                                                    @Valid @RequestBody DepositRequest request) {
         // 1. Generate hash for the incoming request
         String requestHash = idempotencyService.generateRequestHash(Map.of("accountId", id, "request", request));
         // 2. Check whether this idempotency key was already used
         var existingRecord = idempotencyService.findAndValidate(idempotencyKey, requestHash);
         if (existingRecord.isPresent()) {
             IdempotencyRecord record = existingRecord.get();
             // Return cached response for an already completed request
             if (record.getStatus() == IdempotencyStatus.COMPLETED) {
                 try {
                     AccountResponse cachedResponse = objectMapper.readValue(record.getResponseBody(), AccountResponse.class);
                     return ResponseEntity.status(record.getResponseStatus()).body(cachedResponse);
                 } catch (JacksonException ex) {
                     throw new IllegalStateException("Failed to read cached Idempotency response", ex);
                 }
             }
             // Reject requests that are still processing or have failed
             throw new ResponseStatusException(HttpStatus.CONFLICT,
                     "Request with this idempotency key is already processing");
         }
         // 3. Reserve the idempotency key
         idempotencyService.reserve(idempotencyKey, requestHash);
         try {
             // 4. Execute the actual deposit
             AccountResponse response = accountService.deposit(id, request, idempotencyKey);
             // 5. Convert response into JSON
             String responseBody = objectMapper.writeValueAsString(response);
             // 6. Mark idempotency record as COMPLETED
             idempotencyService.complete(
                     idempotencyKey,
                     responseBody,
                     HttpStatus.OK.value());
             return ResponseEntity.ok(response);
         } catch (Exception ex) {
             // 7. Mark Idempotency record as FAILED
             idempotencyService.fail(idempotencyKey, HttpStatus.INTERNAL_SERVER_ERROR.value());
             if (ex instanceof RuntimeException runtimeException) {
                 throw runtimeException;
             }
             throw new IllegalStateException("Failed to process deposit request", ex);
         }
     }
     @Operation(summary = "Withdraw money from account",
                description = "Withdraws the specified amount from an active bank account after validating the available balance")
     @PostMapping("/{id}/withdraw")
     public ResponseEntity<AccountResponse> withdraw(
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody WithdrawalRequest request) {
        // 1. Generate a hash for the incoming request
        String requestHash = idempotencyService.generateRequestHash(
                Map.of(
                        "accountId", id,
                        "request", request));
        // 2. Check whether this idempotency key already exists
        var existingRecord = idempotencyService.findAndValidate(
                idempotencyKey,
                requestHash);
        // 3. Handle an existing idempotency record
        if (existingRecord.isPresent()) {
            IdempotencyRecord record = existingRecord.get();
            // Return cached response if the request was already successful
            if (record.getStatus() == IdempotencyStatus.COMPLETED) {
                try {
                    AccountResponse cachedResponse = objectMapper.readValue(
                            record.getResponseBody(),
                            AccountResponse.class);
                    return ResponseEntity
                            .status(record.getResponseStatus())
                            .body(cachedResponse);
                } catch (JacksonException ex) {
                    throw new IllegalStateException(
                            "Failed to read cached idempotency response", ex);
                }
            }
            // Do not execute an existing PROCESSING or FAILED request again
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request with this idempotency key is already processing or has failed");
        }
        // 4. Reserve the idempotency key before executing the business operation
        idempotencyService.reserve(idempotencyKey, requestHash);
        try {
            // 5. Execute the actual withdrawal
            AccountResponse response = accountService.withdraw(id, request, idempotencyKey);
            // 6. Serialize the response
            String responseBody = objectMapper.writeValueAsString(response);
            // 7. Mark the idempotency record as COMPLETED
            idempotencyService.complete(
                    idempotencyKey,
                    responseBody,
                    HttpStatus.OK.value());
            // 8. Return successful response
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            // 9. Mark the idempotency record as FAILED
            HttpStatus failureStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            if (ex instanceof InsufficientBalanceException ||
                    ex instanceof AccountClosureNotAllowedException) {
                failureStatus = HttpStatus.BAD_REQUEST;
            } else if (ex instanceof AccountNotActiveException) {
                failureStatus = HttpStatus.CONFLICT;
            } else if (ex instanceof AccountNotFoundException) {
                failureStatus = HttpStatus.NOT_FOUND;
            }
            idempotencyService.fail(idempotencyKey, failureStatus.value());
            if (ex instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Failed to process withdrawal request", ex);
        }
    }

    @Operation(summary = "Close bank account",
               description = "Closes an existing bank account while following the account closure business rules")
    @DeleteMapping("/{id}")
     public ResponseEntity<AccountResponse> closeAccount(@PathVariable Long id) {
         return ResponseEntity.ok(accountService.closeAccount(id));
     }

     @Operation(summary = "Get all bank accounts",
                description = "Retrieves bank accounts with optional filtering, pagination and sorting")
     @GetMapping
     public ResponseEntity<Page<AccountResponse>> getAllAccounts(@RequestParam(required = false) String accountHolder,
                                                                 @RequestParam(required = false) AccountStatus status,
                                                                 @RequestParam(required = false)
                                                                 String accountNumber,
                                                                 @RequestParam(defaultValue = "0")
                                                                      @Min(value = 0, message = "Page number cannot be negative") int page,
                                                                 @RequestParam(defaultValue = "10")
                                                                 @Min(value = 1, message = "Page size must be atleast 1")
                                                                 @Max(value = 100, message = "Page size cannot exceed 100")
                                                                 int size,
                                                                 @RequestParam(defaultValue = "id") String sortBy,
                                                                 @RequestParam(defaultValue = "asc") String direction) {
         if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid sort field:" + sortBy);
         }
         Sort sort = direction.equalsIgnoreCase("desc")
                 ? Sort.by(sortBy).descending()
                 : Sort.by(sortBy).ascending();
         Pageable pageable = PageRequest.of(page, size, sort);
         return ResponseEntity.ok(accountService.getAllAccounts(accountHolder, status, accountNumber, pageable));
     }

     @Operation(summary = "Get account transaction history",
                description = "Retrieves paginated and sorted deposit and withdrawal transactions for a specific bank account")
     @GetMapping("{id}/transactions")
     public ResponseEntity<Page<TransactionResponse>> getAccountTransactions(@PathVariable Long id,
                                                                             @RequestParam(defaultValue = "0")
                                                                             @Min(value = 0, message = "Page must be 0 or greater") int page,
                                                                             @RequestParam(defaultValue = "10")
                                                                             @Min(value = 1, message = "Page size must be atleast 1")
                                                                             @Max(value = 100, message = "Page size cannot exceed 100") int size,
                                                                             @RequestParam(defaultValue = "transactionTime") String sortBy,
                                                                             @RequestParam(defaultValue = "desc") String direction) {
         if (!Set.of("id", "amount", "transactionTime", "type").contains(sortBy)) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Transaction sort field: " + sortBy);
         }
         Sort sort = direction.equalsIgnoreCase("desc")
                 ? Sort.by(sortBy).descending()
                 : Sort.by(sortBy).ascending();
         Pageable pageable = PageRequest.of(page, size, sort);
         return ResponseEntity.ok(accountService.getAccountTransactions(id, pageable));
     }

     @GetMapping("/{accountId}/transaction-summary")
     public ResponseEntity<AccountTransactionSummaryResponse> getTransactionSummary(@PathVariable Long accountId) {
         return ResponseEntity.ok(accountService.getTransactionSummary(accountId));
     }

    @GetMapping("/{accountId}/transactions/date-range")
    public ResponseEntity<Page<TransactionResponse>> getTransactionsByDateRange(
            @PathVariable Long accountId,
            @RequestParam LocalDateTime from,
            @RequestParam LocalDateTime to,
            @PageableDefault(size = 10) Pageable pageable) {
         return ResponseEntity.ok(accountService.getAccountTransactionsByDateRange(
                 accountId,
                 from,
                 to,
                 pageable));
    }

    @GetMapping("/{accountId}/daily-transaction-summary")
    public ResponseEntity<List<DailyTransactionSummary>> getDailyTransactionSummary(
            @PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getDailyTransactionSummary(accountId));
    }

    @GetMapping("/{accountId}/transaction-analysis")
    public ResponseEntity<AccountTransactionAnalysis> getAccountTransactionAnalysis(@PathVariable Long accountId) {
         return accountService.getAccountTransactionAnalysis(accountId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
