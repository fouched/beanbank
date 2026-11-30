package com.apex.beanbank.user.internal;

class InvalidRoleRegistrationException extends RuntimeException {
    InvalidRoleRegistrationException(String role) {
        super("Role '" + role + "' is not permitted for self-registration.");
    }
}
