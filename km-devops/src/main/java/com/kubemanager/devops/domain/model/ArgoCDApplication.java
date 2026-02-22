package com.kubemanager.devops.domain.model;

import java.time.Instant;

public record ArgoCDApplication(
        Long id,
        String name,
        Long workspaceId,
        Long clusterId,
        String namespace,
        String argocdName,
        String gitRepoUrl,
        String gitPath,
        String syncStatus,
        String healthStatus,
        Instant lastSyncedAt,
        Instant createdAt,
        Instant updatedAt
) {}
