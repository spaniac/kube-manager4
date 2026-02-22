package com.kubemanager.workspace.adapter.in.rest.dto;

import java.time.Instant;

public record NamespaceBindingResponse(
        Long id,
        Long workspaceId,
        Long clusterId,
        String namespace,
        boolean isManaged,
        Instant createdAt
) {}
