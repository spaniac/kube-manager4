package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record CreateAlertRuleRequest(
        @NotBlank String name,
        String description,
        @NotNull Long clusterId,
        @NotBlank String promqlExpr,
        @NotNull String severity,
        String duration,
        Long channelId,
        Map<String, String> labels,
        Map<String, String> annotations,
        Long createdBy
) {}
