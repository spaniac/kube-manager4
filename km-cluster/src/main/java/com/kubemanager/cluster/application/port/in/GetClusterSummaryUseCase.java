package com.kubemanager.cluster.application.port.in;

import java.util.Map;

public interface GetClusterSummaryUseCase {

    record ClusterSummary(
            long totalClusters,
            long connectedClusters,
            long totalNodes,
            long totalPods,
            long runningPods,
            double cpuUsagePercent,
            double memoryUsagePercent,
            Map<String, Long> countByStatus
    ) {}

    ClusterSummary getSummary();
}
