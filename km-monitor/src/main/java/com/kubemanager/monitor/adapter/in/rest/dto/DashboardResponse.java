package com.kubemanager.monitor.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;

public record DashboardResponse(
        Long id,
        String name,
        String description,
        Long clusterId,
        boolean isDefault,
        List<DashboardPanelResponse> panels,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
