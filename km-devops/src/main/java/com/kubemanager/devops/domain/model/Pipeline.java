package com.kubemanager.devops.domain.model;

import java.time.Instant;

public record Pipeline(
        Long id,
        String name,
        String description,
        Long workspaceId,
        Long clusterId,
        String namespace,
        PipelineType pipelineType,
        PipelineSource source,
        TriggerType triggerType,
        PipelineStatus lastRunStatus,
        Instant lastRunAt,
        boolean isEnabled,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {
    public boolean isDeleted() {
        return deletedAt != null;
    }
}
