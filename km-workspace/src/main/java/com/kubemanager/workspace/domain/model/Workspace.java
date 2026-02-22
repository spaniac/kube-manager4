package com.kubemanager.workspace.domain.model;

import java.time.Instant;

public record Workspace(
        Long id,
        String name,
        String displayName,
        String description,
        Long ownerId,
        WorkspaceStatus status,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {
    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isActive() {
        return status == WorkspaceStatus.ACTIVE && !isDeleted();
    }
}
