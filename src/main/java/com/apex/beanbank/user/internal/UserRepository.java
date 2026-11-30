package com.apex.beanbank.user.internal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface UserRepository extends JpaRepository<UserProfile, UUID> {
    boolean existsByEmailIgnoreCase(String email);
    Optional<UserProfile> findByEmailIgnoreCase(String email);
}
