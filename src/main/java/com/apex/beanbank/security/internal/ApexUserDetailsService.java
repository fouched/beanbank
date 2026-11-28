package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.internal.persistence.AuthUserRecord;
import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
class ApexUserDetailsService implements UserDetailsService {

    private final SecurityMapper securityMapper;

    ApexUserDetailsService(SecurityMapper securityMapper) {
        this.securityMapper = securityMapper;
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AuthUserRecord record = securityMapper.findAuthUserByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return new ApexUserPrincipal(record);
    }

    // Custom UserDetails carrying the UUIDv7 userId so controllers don't need extra DB lookups
    public record ApexUserPrincipal(
            UUID userId,
            String email,
            String passwordHash,
            CredentialStatus status,
            List<GrantedAuthority> authorities
    ) implements UserDetails {

        ApexUserPrincipal(AuthUserRecord record) {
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
}
