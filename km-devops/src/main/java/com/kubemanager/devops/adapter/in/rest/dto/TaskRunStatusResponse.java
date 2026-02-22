package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;

public record TaskRunStatusResponse(
        String name,
        String taskName,
        String status,
        List<StepStatusResponse> steps
) {
    public record StepStatusResponse(
            String name,
            String status,
            Instant startedAt,
            Instant completedAt
    ) {}
}
