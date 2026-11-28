package com.apex.beanbank.account.internal;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(schema = "account_mgmt", name = "accounts")
class Account {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "user_email", nullable = false)
    private String userEmail;

    @Column(name = "account_number", nullable = false, unique = true, length = 11, updatable = false)
    private String accountNumber;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 20)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Account() {
        // Required by JPA
    }

    private Account(UUID id, UUID userId, String userEmail, String accountNumber, Currency currency, AccountType accountType) {
        Instant now = Instant.now();
        this.id = id;
        this.userId = userId;
        this.userEmail = userEmail.toLowerCase();
        this.accountNumber = accountNumber;
        this.balance = BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        this.currency = currency;
        this.accountType = accountType;
        this.status = AccountStatus.ACTIVE;
        this.createdAt = now;
        this.updatedAt = now;
    }

    static Account openStarterAccount(UUID id, UUID userId, String userEmail, String accountNumber) {
        return new Account(id, userId, userEmail, accountNumber, Currency.ZAR, AccountType.CURRENT);
    }

    void changeStatus(AccountStatus newStatus) {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot change status of a CLOSED account.");
        }
        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    UUID getId() { return id; }
    UUID getUserId() { return userId; }
    String getUserEmail() { return userEmail; }
    String getAccountNumber() { return accountNumber; }
    BigDecimal getBalance() { return balance; }
    Currency getCurrency() { return currency; }
    AccountType getAccountType() { return accountType; }
    AccountStatus getStatus() { return status; }
    Instant getCreatedAt() { return createdAt; }
}
