package com.kubemanager.monitor.adapter.in.rest.dto;

import java.time.Instant;
import java.util.Map;

public record ClusterOverviewResponse(
        Long clusterId,
        MetricsResponse metrics,
        Instant timestamp
) {
    public record MetricsResponse(
            double cpuUsagePercent,
            double memoryUsagePercent,
            long podCount,
            long nodeCount,
            Map<String, Long> podStatusDistribution
    ) {}
}
