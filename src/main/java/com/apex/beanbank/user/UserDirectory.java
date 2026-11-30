package com.apex.beanbank.user;

import java.util.Optional;
import java.util.UUID;

// published read-only contract so account module can look up userId by email
public interface UserDirectory {
    Optional<UUID> findUserIdByEmail(String email);
}
