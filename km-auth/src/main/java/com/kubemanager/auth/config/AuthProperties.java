package com.kubemanager.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.auth")
public record AuthProperties(
        int maxFailedAttempts,
        long lockDurationSeconds
) {
    public AuthProperties {
        if (maxFailedAttempts <= 0) maxFailedAttempts = 5;
        if (lockDurationSeconds <= 0) lockDurationSeconds = 1800L;
    }
}
