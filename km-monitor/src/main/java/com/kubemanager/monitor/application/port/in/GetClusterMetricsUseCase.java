package com.kubemanager.monitor.application.port.in;

import java.time.Instant;
import java.util.Map;

public interface GetClusterMetricsUseCase {

    record ClusterOverview(
            Long clusterId,
            double cpuUsagePercent,
            double memoryUsagePercent,
            long podCount,
            long nodeCount,
            Map<String, Long> podStatusDistribution,
            Instant timestamp
    ) {}

    ClusterOverview getClusterOverview(Long clusterId);
}
