package com.kubemanager.monitor.adapter.in.rest.dto;

import java.util.Map;

public record UpdateAlertRuleRequest(
        String name,
        String description,
        String promqlExpr,
        String severity,
        String duration,
        Long channelId,
        Map<String, String> labels,
        Map<String, String> annotations,
        boolean enabled
) {}
