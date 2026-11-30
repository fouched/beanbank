package com.apex.beanbank.user;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(
        UUID userId,
        String email,
        String passwordHash,
        String role,
        Instant occurredAt
) {}
