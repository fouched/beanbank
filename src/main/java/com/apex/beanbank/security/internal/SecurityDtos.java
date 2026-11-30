package com.apex.beanbank.security.internal;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

record LoginRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Must be a valid email address")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {}

record AuthTokenResponse(
        String token,
        String tokenType,
        long expiresInSeconds
) {
    static AuthTokenResponse bearer(String token, long expiresInSeconds) {
        return new AuthTokenResponse(token, "Bearer", expiresInSeconds);
    }
}

record RevokeUserTokensRequest(@NotNull UUID userId) {}
