package com.apex.beanbank.user;

// Dependency-inverted interface so security implements hashing without creating a module cycle
public interface PasswordHasher {
    String encode(CharSequence rawPassword);
}
