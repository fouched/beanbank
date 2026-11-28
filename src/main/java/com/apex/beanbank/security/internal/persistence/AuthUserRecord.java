package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;

import java.util.List;
import java.util.UUID;

public record AuthUserRecord(
        UUID userId,
        String email,
        String passwordHash,
        CredentialStatus status,
        List<String> roles,
        List<String> permissions
) {}
