package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.HasPermission;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
class PermissionAuthorizationManager implements AuthorizationManager<MethodInvocation> {

    private final RolePermissionLookupService permissionLookupService;

    PermissionAuthorizationManager(RolePermissionLookupService permissionLookupService) {
        this.permissionLookupService = permissionLookupService;
    }

    @Override
    public AuthorizationResult authorize(Supplier<? extends Authentication> authentication, MethodInvocation invocation) {
        HasPermission annotation = AnnotationUtils.findAnnotation(invocation.getMethod(), HasPermission.class);
        if (annotation == null && invocation.getThis() != null) {
            annotation = AnnotationUtils.findAnnotation(invocation.getThis().getClass(), HasPermission.class);
        }
        if (annotation == null) {
            return new AuthorizationDecision(false);
        }

        Authentication auth = authentication.get();
        if (auth == null || !auth.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        Set<String> roleNames = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .collect(Collectors.toSet());

        Set<String> grantedPermissions = permissionLookupService.getPermissionsForRoles(roleNames);
        boolean allowed = grantedPermissions.contains(annotation.value());

        return new AuthorizationDecision(allowed);
    }
}
