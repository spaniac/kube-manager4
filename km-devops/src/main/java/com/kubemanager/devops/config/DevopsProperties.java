package com.kubemanager.devops.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.devops")
public record DevopsProperties(
        String tektonNamespace
) {}
