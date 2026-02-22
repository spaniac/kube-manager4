package com.kubemanager.monitor.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record DashboardPanelRequest(
        String panelKey,
        @NotBlank String title,
        @NotNull String panelType,
        @NotBlank String promqlQuery,
        int positionX,
        int positionY,
        int width,
        int height,
        Map<String, Object> options,
        int sortOrder
) {}
