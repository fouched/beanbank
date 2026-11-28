package com.apex.beanbank.account.internal;

import com.apex.beanbank.security.UserRegisteredEvent;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class AccountRegistrationListener {

    private final AccountService accountService;

    AccountRegistrationListener(AccountService accountService) {
        this.accountService = accountService;
    }

    @ApplicationModuleListener
    void on(UserRegisteredEvent event) {
        accountService.createStarterAccountForUser(event.userId(), event.email());
    }
}
