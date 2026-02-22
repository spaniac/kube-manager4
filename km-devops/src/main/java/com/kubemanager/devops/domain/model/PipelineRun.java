package com.kubemanager.devops.domain.model;

import java.time.Instant;
import java.util.Map;

public record PipelineRun(
        Long id,
        Long pipelineId,
        String runName,
        PipelineStatus status,
        TriggerType triggerType,
        Map<String, Object> triggerInfo,
        Map<String, String> params,
        Instant startedAt,
        Instant completedAt,
        Integer durationSeconds,
        Long createdBy
) {}
