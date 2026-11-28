package com.apex.beanbank.security.internal;

import com.apex.beanbank.security.ApexUserPrincipal;
import com.apex.beanbank.security.internal.persistence.AuthUserRecord;
import com.apex.beanbank.security.internal.persistence.SecurityMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

}
