package com.kubemanager.appstore.domain.model;

import java.time.Instant;

public record ChartRepository(
        Long id,
        String name,
        String url,
        RepoType repoType,
        String credentialEncrypted,
        boolean isEnabled,
        Instant lastSyncedAt,
        SyncStatus syncStatus,
        Instant createdAt,
        Instant updatedAt
) {}
