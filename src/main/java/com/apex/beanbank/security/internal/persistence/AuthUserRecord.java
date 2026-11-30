package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;

import java.util.List;
import java.util.UUID;

public record AuthUserRecord(
        UUID userId,
        String username,
        String passwordHash,
        CredentialStatus status,
        List<String> roles
) {}
