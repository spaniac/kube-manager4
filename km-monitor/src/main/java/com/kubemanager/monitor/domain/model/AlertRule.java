package com.kubemanager.monitor.domain.model;

import java.time.Instant;
import java.util.Map;

public record AlertRule(
        Long id,
        String name,
        String description,
        Long clusterId,
        String promqlExpr,
        AlertSeverity severity,
        String duration,
        Long channelId,
        Map<String, String> labels,
        Map<String, String> annotations,
        boolean enabled,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
