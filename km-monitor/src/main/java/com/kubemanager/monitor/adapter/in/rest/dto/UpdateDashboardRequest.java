package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.Size;

import java.util.List;

public record UpdateDashboardRequest(
        @Size(max = 100) String name,
        String description,
        boolean isDefault,
        List<DashboardPanelRequest> panels
) {}
