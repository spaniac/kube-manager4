package com.kubemanager.devops.domain.model;

import java.time.Instant;

public record GitRepository(
        Long id,
        String name,
        String url,
        GitProvider provider,
        String defaultBranch,
        Long credentialId,
        Long workspaceId,
        String webhookSecretEncrypted,
        Instant lastSyncedAt,
        Instant createdAt,
        Instant updatedAt
) {}
