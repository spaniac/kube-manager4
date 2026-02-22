package com.kubemanager.monitor.application.port.in;

import java.util.List;
import java.util.Map;

public interface GetActiveAlertsUseCase {

    record ActiveAlert(
            String name,
            String state,
            String severity,
            String message,
            Map<String, String> labels,
            String activeAt
    ) {}

    List<ActiveAlert> getActiveAlerts(Long clusterId);
}
