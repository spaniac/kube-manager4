package com.kubemanager.workspace.domain.model;

import java.time.Instant;

public record NamespaceBinding(
        Long id,
        Long workspaceId,
        Long clusterId,
        String namespace,
        boolean isManaged,
        Instant createdAt
) {}
