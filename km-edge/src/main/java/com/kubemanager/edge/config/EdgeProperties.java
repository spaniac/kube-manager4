package com.kubemanager.edge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.edge")
public record EdgeProperties(
        String cloudCoreAddress
) {}
