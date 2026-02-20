package com.kubemanager.cluster.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "km.cluster")
public record ClusterProperties(
        HealthCheckProperties healthCheck
) {
    public record HealthCheckProperties(
            Duration interval,
            Duration timeout
    ) {
        public HealthCheckProperties {
            if (interval == null) interval = Duration.ofSeconds(30);
            if (timeout == null) timeout = Duration.ofSeconds(10);
        }
    }

    public ClusterProperties {
        if (healthCheck == null) healthCheck = new HealthCheckProperties(null, null);
    }
}
