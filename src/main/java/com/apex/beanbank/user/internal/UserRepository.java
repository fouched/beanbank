package com.apex.beanbank.user.internal;

import com.apex.beanbank.user.internal.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

interface UserRepository extends JpaRepository<UserProfile, UUID> {
}
