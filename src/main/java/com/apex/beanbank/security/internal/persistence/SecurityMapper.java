package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Mapper
public interface SecurityMapper {

    Optional<AuthCredentialsRecord> findCredentialsByEmail(@Param("email") String email);

    List<String> findRolesByUserId(@Param("userId") UUID userId);

    boolean existsByEmail(@Param("email") String email);

    void insertUserCredentials(
            @Param("userId") UUID userId,
            @Param("email") String email,
            @Param("passwordHash") String passwordHash,
            @Param("status") CredentialStatus status
    );

    void assignRoleByName(@Param("userId") UUID userId, @Param("roleName") String roleName);

    Set<String> findPermissionsByRoleNames(@Param("roleNames") Set<String> roleNames);

    int updateCredentialStatus(
            @Param("userId") UUID userId,
            @Param("status") CredentialStatus status
    );

}
