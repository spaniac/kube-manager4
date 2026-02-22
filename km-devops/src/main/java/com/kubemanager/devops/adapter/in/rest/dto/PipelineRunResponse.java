package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record PipelineRunResponse(
        Long id,
        Long pipelineId,
        String runName,
        String status,
        String triggerType,
        Map<String, String> params,
        Instant startedAt,
        Instant completedAt,
        Integer durationSeconds,
        Long createdBy
) {}
