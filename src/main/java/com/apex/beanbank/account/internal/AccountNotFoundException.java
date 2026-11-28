package com.apex.beanbank.account.internal;

class AccountNotFoundException extends RuntimeException {
    AccountNotFoundException(String accountNumber) {
        super("Account not found: " + accountNumber);
    }
}
