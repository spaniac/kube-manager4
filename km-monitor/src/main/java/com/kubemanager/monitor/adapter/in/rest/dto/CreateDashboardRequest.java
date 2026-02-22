package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateDashboardRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        Long clusterId,
        boolean isDefault,
        List<DashboardPanelRequest> panels,
        Long createdBy
) {}
