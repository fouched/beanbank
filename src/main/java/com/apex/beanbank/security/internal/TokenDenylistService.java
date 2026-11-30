package com.apex.beanbank.security.internal;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
class TokenDenylistService {

    private final Cache<String, Boolean> revokedTokens;
    private final Cache<UUID, Instant> revokedUsers;

    TokenDenylistService(JwtProperties jwtProperties) {
        this.revokedTokens = Caffeine.newBuilder()
                .expireAfterWrite(jwtProperties.accessTokenTtl())
                .maximumSize(100_000)
                .build();

        this.revokedUsers = Caffeine.newBuilder()
                .expireAfterWrite(jwtProperties.accessTokenTtl())
                .maximumSize(50_000)
                .build();
    }

    void revokeToken(String jti) {
        if (jti != null) {
            revokedTokens.put(jti, Boolean.TRUE);
        }
    }

    void revokeAllForUser(UUID userId) {
        revokedUsers.put(userId, Instant.now());
    }

    boolean isRevoked(String jti, UUID userId, Instant issuedAt) {
        if (jti != null && revokedTokens.getIfPresent(jti) != null) {
            return true;
        }
        Instant userRevokedAt = revokedUsers.getIfPresent(userId);
        return userRevokedAt != null && issuedAt != null && !issuedAt.isAfter(userRevokedAt);
    }
}
