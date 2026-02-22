package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;

public record ArgoCDApplicationResponse(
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
