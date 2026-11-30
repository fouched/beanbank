package com.apex.beanbank.security.internal.persistence;

import com.apex.beanbank.security.internal.CredentialStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface SecurityMapper {

    boolean existsByUsername(@Param("username") String username);

    void insertUserCredentials(
            @Param("userId") UUID userId,
            @Param("username") String username,
            @Param("passwordHash") String passwordHash,
            @Param("status") CredentialStatus status
    );

    void assignRoleByName(
            @Param("userId") UUID userId,
            @Param("roleName") String roleName
    );

    Optional<AuthCredentialsRecord> findCredentialsByUsername(@Param("username") String username);

    List<String> findRolesByUserId(@Param("userId") UUID userId);

    List<String> findPermissionsByRoleNames(@Param("roleNames") Collection<String> roleNames);

    int updateCredentialStatus(
            @Param("userId") UUID userId,
            @Param("status") CredentialStatus status
    );
}
