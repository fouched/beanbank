package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Mapper
public interface SecurityMapper {

    Optional<AuthUserRecord> findAuthUserByEmail(@Param("email") String email);

    boolean existsByEmail(@Param("email") String email);

    void insertUserCredentials(
            @Param("userId") UUID userId,
            @Param("email") String email,
            @Param("passwordHash") String passwordHash,
            @Param("status") CredentialStatus status
    );

    void assignRoleByName(@Param("userId") UUID userId, @Param("roleName") String roleName);

    Set<String> findPermissionsByRoleNames(@Param("roleNames") Set<String> roleNames);
}
