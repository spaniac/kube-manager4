package com.kubemanager.notification.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "km.notification")
public record NotificationProperties(
        RetryProperties retry,
        SseProperties sse
) {
    public record RetryProperties(
            int maxRetries,
            Duration retryDelay
    ) {
        public RetryProperties {
            if (maxRetries <= 0) maxRetries = 3;
            if (retryDelay == null) retryDelay = Duration.ofSeconds(5);
        }
    }

    public record SseProperties(
            Duration timeout
    ) {
        public SseProperties {
            if (timeout == null) timeout = Duration.ofMinutes(30);
        }
    }

    public NotificationProperties {
        if (retry == null) retry = new RetryProperties(0, null);
        if (sse == null) sse = new SseProperties(null);
    }
}
