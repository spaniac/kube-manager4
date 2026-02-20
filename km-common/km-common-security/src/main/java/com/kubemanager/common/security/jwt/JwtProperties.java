package com.kubemanager.common.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.auth.jwt")
public record JwtProperties(
        String secret,
        long accessExpiration,   // seconds, default 3600
        long refreshExpiration   // seconds, default 604800
) {
    public JwtProperties {
        if (accessExpiration <= 0) accessExpiration = 3600L;
        if (refreshExpiration <= 0) refreshExpiration = 604800L;
    }
}
