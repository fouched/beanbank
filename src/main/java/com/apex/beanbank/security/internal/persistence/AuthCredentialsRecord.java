package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;

import java.util.UUID;

public record AuthCredentialsRecord(
        UUID userId,
        String username,
        String passwordHash,
        CredentialStatus status
) {}
