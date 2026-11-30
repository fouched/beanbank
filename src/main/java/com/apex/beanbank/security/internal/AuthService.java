package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.ApexUserPrincipal;
import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
class AuthService {

    private final SecurityMapper securityMapper;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;
    private final TokenDenylistService tokenDenylistService;

    AuthService(
            SecurityMapper securityMapper,
            JwtTokenService jwtTokenService,
            AuthenticationManager authenticationManager,
            TokenDenylistService tokenDenylistService
    ) {
        this.securityMapper = securityMapper;
        this.jwtTokenService = jwtTokenService;
        this.authenticationManager = authenticationManager;
        this.tokenDenylistService = tokenDenylistService;
    }

    public String login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        ApexUserPrincipal principal = (ApexUserPrincipal) authentication.getPrincipal();
        return jwtTokenService.generateAccessToken(principal);
    }

    @Transactional
    public void revokeUserAccess(UUID userId) {
        int updated = securityMapper.updateCredentialStatus(userId, CredentialStatus.LOCKED);
        if (updated == 0) {
            throw new IllegalArgumentException("User not found: " + userId);
        }
        tokenDenylistService.revokeAllForUser(userId);
    }
}
