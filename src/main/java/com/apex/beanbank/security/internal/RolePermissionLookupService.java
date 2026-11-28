package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.TreeSet;

@Service
class RolePermissionLookupService {

    private final SecurityMapper securityMapper;

    RolePermissionLookupService(SecurityMapper securityMapper) {
        this.securityMapper = securityMapper;
    }

    /**
     * Normalizes the role set into a sorted TreeSet so cache keys are deterministic
     * regardless of authority iteration order in the JWT.
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "rolePermissions", key = "new java.util.TreeSet(#roleNames)")
    public Set<String> getPermissionsForRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return Set.of();
        }
        return Set.copyOf(securityMapper.findPermissionsByRoleNames(new TreeSet<>(roleNames)));
    }
}
