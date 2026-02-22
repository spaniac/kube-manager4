package com.kubemanager.monitor.domain.model;

public record MetricValue(
        double timestamp,
        String value
) {}
