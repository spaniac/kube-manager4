package com.kubemanager.monitor.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record AlertRuleResponse(
        Long id,
        String name,
        String description,
        Long clusterId,
        String promqlExpr,
        String severity,
        String duration,
        Long channelId,
        Map<String, String> labels,
        Map<String, String> annotations,
        boolean enabled,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
