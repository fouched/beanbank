package com.apex.beanbank.security.internal;

class EmailAlreadyRegisteredException extends RuntimeException {
    EmailAlreadyRegisteredException(String email) {
        super("An account with this email already exists.");
    }
}
