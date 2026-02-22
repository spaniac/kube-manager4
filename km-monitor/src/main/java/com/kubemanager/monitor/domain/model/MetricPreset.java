package com.kubemanager.monitor.domain.model;

public record MetricPreset(
        Long id,
        String name,
        String category,
        String displayName,
        String promqlQuery,
        String unit,
        String description,
        int sortOrder
) {}
