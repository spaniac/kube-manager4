package com.kubemanager.monitor.domain.model;

import java.util.Map;

public record DashboardPanel(
        Long id,
        String panelKey,
        String title,
        PanelType panelType,
        String promqlQuery,
        PanelPosition position,
        Map<String, Object> options,
        int sortOrder
) {}
