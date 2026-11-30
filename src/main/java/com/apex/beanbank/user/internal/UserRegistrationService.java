package com.apex.beanbank.user.internal;

import com.apex.beanbank.user.PasswordHasher;
import com.apex.beanbank.user.UserRegisteredEvent;
import com.fasterxml.uuid.Generators;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
class UserRegistrationService {

    private static final String DEFAULT_ROLE = "CUSTOMER";
    private static final Set<String> SELF_REGISTER_ALLOWED_ROLES = Set.of(DEFAULT_ROLE);

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final ApplicationEventPublisher events;

    UserRegistrationService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            ApplicationEventPublisher events
    ) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.events = events;
    }

    @Transactional
    public UserProfile register(RegisterUserRequest request) {
        String targetRole = resolveAndValidateRole(request.role());
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new EmailAlreadyRegisteredException(normalizedEmail);
        }

        UUID userId = Generators.timeBasedEpochGenerator().generate(); // UUIDv7
        String passwordHash = passwordHasher.encode(request.password());

        UserProfile profile = UserProfile.create(
                userId,
                normalizedEmail,
                request.firstName().trim(),
                request.lastName().trim()
        );
        userRepository.save(profile);

        events.publishEvent(new UserRegisteredEvent(
                userId,
                normalizedEmail,
                passwordHash,
                targetRole,
                Instant.now()
        ));

        return profile;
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
}
