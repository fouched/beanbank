package com.apex.beanbank.security.internal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;

@ConfigurationProperties(prefix = "apex.security.jwt")
record JwtProperties(
        RSAPublicKey publicKey,
        RSAPrivateKey privateKey,
        String issuer,
        Duration accessTokenTtl
) {}
