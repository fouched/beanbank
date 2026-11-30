package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.ApexUserPrincipal;
import com.apex.beanbank.security.UserRegisteredEvent;
import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import com.fasterxml.uuid.Generators;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
class AuthService {

    private static final String DEFAULT_ROLE = "CUSTOMER";
    private static final Set<String> SELF_REGISTER_ALLOWED_ROLES = Set.of(DEFAULT_ROLE);

    private final SecurityMapper securityMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;
    private final ApplicationEventPublisher events;
    private final TokenDenylistService tokenDenylistService;

    AuthService(
            SecurityMapper securityMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            AuthenticationManager authenticationManager,
            ApplicationEventPublisher events,
            TokenDenylistService tokenDenylistService
    ) {
        this.securityMapper = securityMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.authenticationManager = authenticationManager;
        this.events = events;
        this.tokenDenylistService = tokenDenylistService;
    }

    @Transactional
    public String register(RegisterRequest request) {
        String targetRole = resolveAndValidateRole(request.role());

        if (securityMapper.existsByEmail(request.email())) {
            throw new EmailAlreadyRegisteredException(request.email());
        }

        UUID userId = Generators.timeBasedEpochGenerator().generate(); // UUIDv7
        String passwordHash = passwordEncoder.encode(request.password());

        securityMapper.insertUserCredentials(userId, request.email(), passwordHash, CredentialStatus.ACTIVE);
        securityMapper.assignRoleByName(userId, targetRole);

        events.publishEvent(new UserRegisteredEvent(
                userId,
                request.email(),
                request.firstName(),
                request.lastName(),
                Instant.now()
        ));

        ApexUserPrincipal principal = new ApexUserPrincipal(
                userId,
                request.email(),
                passwordHash,
                CredentialStatus.ACTIVE,
                List.of(new SimpleGrantedAuthority("ROLE_" + targetRole))
        );

        return jwtTokenService.generateAccessToken(principal);
    }

    public String login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        ApexUserPrincipal principal = (ApexUserPrincipal) authentication.getPrincipal();
        return jwtTokenService.generateAccessToken(principal);
    }

    private String resolveAndValidateRole(String requestedRole) {
        if (requestedRole == null || requestedRole.isBlank()) {
            return DEFAULT_ROLE;
        }
        String normalized = requestedRole.trim().toUpperCase(Locale.ROOT);
        if (!SELF_REGISTER_ALLOWED_ROLES.contains(normalized)) {
            throw new InvalidRoleRegistrationException(requestedRole);
        }
        return normalized;
    }

    @Transactional
    public void revokeUserAccess(UUID userId) {
        int updated = securityMapper.updateCredentialStatus(userId, CredentialStatus.LOCKED);
        if (updated == 0) {
            throw new IllegalArgumentException("User not found: " + userId); // Or your dedicated UserNotFoundException
        }
        tokenDenylistService.revokeAllForUser(userId);
    }
}
