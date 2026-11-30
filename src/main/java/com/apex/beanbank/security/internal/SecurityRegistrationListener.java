package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import com.apex.beanbank.user.UserRegisteredEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class SecurityRegistrationListener {

    private static final Logger log = LoggerFactory.getLogger(SecurityRegistrationListener.class);

    private final SecurityMapper securityMapper;

    SecurityRegistrationListener(SecurityMapper securityMapper) {
        this.securityMapper = securityMapper;
    }

    @ApplicationModuleListener
    void on(UserRegisteredEvent event) {
        if (securityMapper.existsByUsername(event.email())) {
            log.debug("Credentials already exist for username={}, skipping idempotently.", event.email());
            return;
        }

        securityMapper.insertUserCredentials(
                event.userId(),
                event.email(),
                event.passwordHash(),
                CredentialStatus.ACTIVE
        );
        securityMapper.assignRoleByName(event.userId(), event.role());
    }
}
