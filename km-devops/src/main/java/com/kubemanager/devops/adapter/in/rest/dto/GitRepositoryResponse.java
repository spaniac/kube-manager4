package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;

public record GitRepositoryResponse(
        Long id,
        String name,
        String url,
        String provider,
        String defaultBranch,
        Long credentialId,
        Long workspaceId,
        Instant lastSyncedAt,
        Instant createdAt,
        Instant updatedAt
) {}
