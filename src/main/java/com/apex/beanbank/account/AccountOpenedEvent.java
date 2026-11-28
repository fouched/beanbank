package com.apex.beanbank.account;

import java.time.Instant;
import java.util.UUID;

public record AccountOpenedEvent(
        UUID accountId,
        UUID userId,
        String email,
        String accountNumber,
        String accountType,
        String currency,
        Instant occurredAt
) {}
