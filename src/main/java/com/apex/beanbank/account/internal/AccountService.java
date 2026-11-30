package com.apex.beanbank.account.internal;

import com.apex.beanbank.account.AccountOpenedEvent;
import com.apex.beanbank.user.UserDirectory;
import com.fasterxml.uuid.Generators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final UserDirectory userDirectory;
    private final ApplicationEventPublisher events;

    AccountService(
            AccountRepository accountRepository,
            UserDirectory userDirectory,
            ApplicationEventPublisher events
    ) {
        this.accountRepository = accountRepository;
        this.userDirectory = userDirectory;
        this.events = events;
    }

    @Transactional
    public void createStarterAccountForUser(UUID userId) {
        if (accountRepository.existsByUserId(userId)) {
            log.debug("Starter account already exists for userId={}, skipping idempotently.", userId);
            return;
        }

        UUID accountId = Generators.timeBasedEpochGenerator().generate();
        String accountNumber = generateUniqueAccountNumber();

        Account account = Account.openStarterAccount(accountId, userId, accountNumber);
        accountRepository.save(account);

        events.publishEvent(new AccountOpenedEvent(
                account.getId(),
                account.getUserId(),
                account.getAccountNumber(),
                account.getAccountType().name(),
                account.getCurrency().name(),
                Instant.now()
        ));
    }

    @Transactional(readOnly = true)
    public List<Account> getAccountsForUser(UUID userId) {
        return accountRepository.findAllByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Account getOwnedAccount(String accountNumber, UUID callerUserId) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        if (!account.getUserId().equals(callerUserId)) {
            // return generic 404 so attackers cannot enumerate valid account numbers
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    @Transactional(readOnly = true)
    public List<Account> search(String accountNumber, String email) {
        if (email != null && !email.isBlank()) {
            return userDirectory.findUserIdByEmail(email.trim())
                    .map(accountRepository::findAllByUserId)
                    .orElseGet(List::of);
        }
        if (accountNumber != null && !accountNumber.isBlank()) {
            return accountRepository.findByAccountNumber(accountNumber.trim())
                    .map(List::of)
                    .orElseThrow(() -> new AccountNotFoundException(accountNumber.trim()));
        }
        throw new IllegalArgumentException("Either accountNumber or email must be provided for search.");
    }

    @Transactional(readOnly = true)
    public Page<Account> getAll(Pageable pageable) {
        return accountRepository.findAll(pageable);
    }

    @Transactional
    public Account changeStatus(String accountNumber, AccountStatus newStatus) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
        account.changeStatus(newStatus);
        return accountRepository.save(account);
    }

    private String generateUniqueAccountNumber() {
        for (int attempt = 0; attempt < 20; attempt++) {
            long digits = 10_000_000_000L + RANDOM.nextLong(90_000_000_000L);
            String candidate = String.format("%011d", digits);

            if (!accountRepository.existsByAccountNumber(candidate)) {
                return candidate;
            }
            log.warn("Collision detected on random 11-digit account number {}, retrying...", candidate);
        }
        throw new IllegalStateException("Failed to generate a unique 11-digit account number after 20 attempts.");
    }
}
