package com.kubemanager.workspace.adapter.in.rest.dto;

import java.time.Instant;

public record WorkspaceQuotaResponse(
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
