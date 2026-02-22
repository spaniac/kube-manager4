package com.kubemanager.monitor.adapter.in.rest.dto;

import java.util.Map;

public record DashboardPanelResponse(
        Long id,
        String panelKey,
        String title,
        String panelType,
        String promqlQuery,
        int positionX,
        int positionY,
        int width,
        int height,
        Map<String, Object> options,
        int sortOrder
) {}
