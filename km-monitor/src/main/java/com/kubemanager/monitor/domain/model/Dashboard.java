package com.kubemanager.monitor.domain.model;

import java.time.Instant;
import java.util.List;

public record Dashboard(
        Long id,
        String name,
        String description,
        Long clusterId,
        boolean isDefault,
        List<DashboardPanel> panels,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {
    public boolean isDeleted() {
        return deletedAt != null;
    }
}
