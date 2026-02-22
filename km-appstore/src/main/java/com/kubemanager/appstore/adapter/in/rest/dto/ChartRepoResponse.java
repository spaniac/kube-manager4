package com.kubemanager.appstore.adapter.in.rest.dto;

import java.time.Instant;

public record ChartRepoResponse(
        Long id,
        String name,
        String url,
        String repoType,
        boolean isEnabled,
        Instant lastSyncedAt,
        String syncStatus,
        Instant createdAt,
        Instant updatedAt
) {}
