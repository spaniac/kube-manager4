package com.kubemanager.monitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.monitor")
public record MonitorProperties(
        String prometheusUrl
) {}
