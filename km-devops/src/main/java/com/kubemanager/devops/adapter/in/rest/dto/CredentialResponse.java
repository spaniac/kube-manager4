package com.kubemanager.devops.adapter.in.rest.dto;

import java.time.Instant;

public record CredentialResponse(
        Long id,
        String name,
        Long workspaceId,
        String credentialType,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
