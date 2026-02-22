package com.kubemanager.monitor.adapter.in.rest.dto;

public record MetricPresetResponse(
        Long id,
        String name,
        String category,
        String displayName,
        String promqlQuery,
        String unit,
        String description
) {}
