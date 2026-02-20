package com.kubemanager.resource.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.resource")
public record ResourceProperties(
        int watchTimeoutSeconds,
        int logStreamTimeoutSeconds
) {
    public ResourceProperties {
        if (watchTimeoutSeconds <= 0) watchTimeoutSeconds = 3600;
        if (logStreamTimeoutSeconds <= 0) logStreamTimeoutSeconds = 3600;
    }
}
