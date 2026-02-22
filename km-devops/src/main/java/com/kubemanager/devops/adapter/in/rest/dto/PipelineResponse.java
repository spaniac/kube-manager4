package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;

public record PipelineResponse(
        Long id,
        String name,
        String description,
        Long workspaceId,
        Long clusterId,
        String namespace,
        String pipelineType,
        Long gitRepoId,
        String gitBranch,
        String pipelineFilePath,
        String triggerType,
        String lastRunStatus,
        Instant lastRunAt,
        boolean isEnabled,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
