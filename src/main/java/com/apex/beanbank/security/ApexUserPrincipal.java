package com.apex.beanbank.security;

import com.apex.beanbank.security.internal.CredentialStatus;
import com.apex.beanbank.security.internal.persistence.AuthUserRecord;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

// Custom UserDetails carrying the UUIDv7 userId so controllers don't need extra DB lookups
public record ApexUserPrincipal(
        UUID userId,
        String email,
        String passwordHash,
        CredentialStatus status,
        List<GrantedAuthority> authorities
) implements UserDetails {

    public ApexUserPrincipal(AuthUserRecord record) {
        this(
                record.userId(),
                record.email(),
                record.passwordHash(),
                record.status(),
                buildAuthorities(record)
        );
    }

    private static List<GrantedAuthority> buildAuthorities(AuthUserRecord record) {
        List<GrantedAuthority> auths = new ArrayList<>();
        if (record.roles() != null) {
            record.roles().stream()
                    .filter(Objects::nonNull)
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .forEach(auths::add);
        }
        if (record.permissions() != null) {
            record.permissions().stream()
                    .filter(Objects::nonNull)
                    .map(SimpleGrantedAuthority::new)
                    .forEach(auths::add);
        }
        return List.copyOf(auths);
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonLocked() { return status != CredentialStatus.LOCKED; }
    @Override public boolean isEnabled() { return status != CredentialStatus.DISABLED; }
}
