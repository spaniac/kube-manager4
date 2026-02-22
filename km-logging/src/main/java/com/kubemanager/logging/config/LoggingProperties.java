package com.kubemanager.logging.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.logging")
public record LoggingProperties(
        RetentionProperties retention
) {
    public record RetentionProperties(
            int days
    ) {
        public RetentionProperties {
            if (days <= 0) days = 90;
        }
    }

    public LoggingProperties {
        if (retention == null) retention = new RetentionProperties(90);
    }
}
