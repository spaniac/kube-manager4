package com.kubemanager.devops.domain.model;

import java.time.Instant;

public record GitCredential(
        Long id,
        String name,
        Long workspaceId,
        CredentialType credentialType,
        String dataEncrypted,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
