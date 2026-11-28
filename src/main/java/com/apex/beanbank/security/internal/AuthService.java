package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.UserRegisteredEvent;
import com.apex.beanbank.security.internal.ApexUserDetailsService.ApexUserPrincipal;
import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import com.fasterxml.uuid.Generators; // java-uuid-generator for UUIDv7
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
import java.util.UUID;

@Service
class AuthService {

    private final SecurityMapper securityMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final AuthenticationManager authenticationManager;
    private final ApplicationEventPublisher events;

    AuthService(
            SecurityMapper securityMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            AuthenticationManager authenticationManager,
            ApplicationEventPublisher events
    ) {
        this.securityMapper = securityMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.authenticationManager = authenticationManager;
        this.events = events;
    }

    @Transactional
    public String register(RegisterRequest request) {
        if (securityMapper.existsByEmail(request.email())) {
            throw new EmailAlreadyRegisteredException(request.email());
        }

        UUID userId = Generators.timeBasedEpochGenerator().generate(); // UUIDv7
        String passwordHash = passwordEncoder.encode(request.password());

        securityMapper.insertUserCredentials(userId, request.email(), passwordHash, CredentialStatus.ACTIVE);
        securityMapper.assignDefaultCustomerRole(userId);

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
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))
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
}
