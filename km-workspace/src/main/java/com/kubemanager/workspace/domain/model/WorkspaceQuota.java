package com.kubemanager.workspace.domain.model;

import java.time.Instant;

public record WorkspaceQuota(
        Long id,
        Long workspaceId,
        String cpuLimit,
        String memoryLimit,
        Integer podLimit,
        int namespaceLimit,
        String storageLimit,
        Instant createdAt,
        Instant updatedAt
) {}
