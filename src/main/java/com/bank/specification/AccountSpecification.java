package com.bank.specification;

import com.bank.entity.Account;
import com.bank.entity.AccountStatus;
import org.springframework.data.jpa.domain.Specification;

public class AccountSpecification {
    public static Specification<Account> hasAccountHolder(String accountHolder) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.like(
                criteriaBuilder.lower(root.get("accountHolder")),
                "%" + accountHolder.toLowerCase() + "%"
        );
    }

    public static Specification<Account> hasStatus(AccountStatus status) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status);
    }

    public static Specification<Account> hasAccountNumber(String accountNumber) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("accountNumber"), accountNumber);
    }

    public static Specification<Account> withFilters(String accountHolder, AccountStatus status, String accountNumber) {
        Specification<Account> specification = (root, query, criteriaBuilder) ->
                criteriaBuilder.conjunction();

        if (accountHolder != null && !accountHolder.isBlank()) {
            specification = specification.and(hasAccountHolder(accountHolder));
        }

        if (status != null) {
            specification = specification.and(hasStatus(status));
        }

        if (accountNumber != null  && !accountNumber.isBlank()) {
            specification = specification.and(hasAccountNumber(accountNumber));
        }

        return specification;
    }
}
