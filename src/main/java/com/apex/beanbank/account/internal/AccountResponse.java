package com.apex.beanbank.account.internal;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

record AccountResponse(
        UUID id,
        UUID userId,
        String userEmail,
        String accountNumber,
        BigDecimal balance,
        Currency currency,
        AccountType accountType,
        AccountStatus status,
        Instant createdAt
) {
    static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUserId(),
                account.getUserEmail(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getCurrency(),
                account.getAccountType(),
                account.getStatus(),
                account.getCreatedAt()
        );
    }
}

record ChangeAccountStatusRequest(
        @NotNull(message = "Account status is required")
        AccountStatus status
) {}
