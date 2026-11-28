package com.bank.controller;

import com.bank.dto.*;
import com.bank.entity.AccountStatus;
import com.bank.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/accounts")
@Validated
public class AccountController {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id",
            "accountHolder",
            "accountNumber",
            "balance",
            "status",
            "createdAt");

    private final AccountService accountService;

     public AccountController(AccountService accountService){
         this.accountService = accountService;
     }

     @GetMapping("/{id}")
     public ResponseEntity<AccountResponse> getAccount(@PathVariable Long id){
         return ResponseEntity.ok(accountService.getAccount(id));
     }

     @PostMapping
     public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
         AccountResponse response = accountService.createAccount(request);
         return ResponseEntity.status(HttpStatus.CREATED).body(response);
     }

     @PutMapping("/{id}")
     public ResponseEntity<AccountResponse> updateAccount(@PathVariable Long id,
                                                          @Valid @RequestBody AccountUpdateRequest request) {
         return ResponseEntity.ok(accountService.updateAccount(id, request));
     }

     @PostMapping("/{id}/deposit")
     public ResponseEntity<AccountResponse> deposit(@PathVariable Long id,
                                                    @Valid @RequestBody DepositRequest request) {
         return ResponseEntity.ok(accountService.deposit(id, request));
     }

     @PostMapping("/{id}/withdraw")
     public ResponseEntity<AccountResponse> withdraw(@PathVariable Long id,
                                                     @Valid @RequestBody WithdrawalRequest request) {
         return ResponseEntity.ok(accountService.withdraw(id, request));
     }

     @DeleteMapping("/{id}")
     public ResponseEntity<AccountResponse> closeAccount(@PathVariable Long id) {
         return ResponseEntity.ok(accountService.closeAccount(id));
     }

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
}
