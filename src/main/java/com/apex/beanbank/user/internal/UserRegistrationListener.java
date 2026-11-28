package com.apex.beanbank.user.internal;

import com.apex.beanbank.security.UserRegisteredEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class UserRegistrationListener {

    private final UserRepository userRepository;

    UserRegistrationListener(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ApplicationModuleListener
    void on(UserRegisteredEvent event) {
        if (userRepository.existsById(event.userId())) {
            return; // Idempotency guard for at-least-once event delivery
        }

        UserProfile profile = UserProfile.create(
                event.userId(),
                event.email(),
                event.firstName(),
                event.lastName()
        );
        userRepository.save(profile);
    }
}
