package com.kubemanager.appstore.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.appstore")
public record AppstoreProperties(
        String helmBinaryPath
) {}
