package com.kubemanager.cluster.application.port.in;

import java.util.Map;

public interface GetClusterSummaryUseCase {

    record ClusterSummary(
            long totalClusters,
            long totalNodes,
            Map<String, Long> countByStatus
    ) {}

    ClusterSummary getSummary();
}
