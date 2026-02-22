package com.kubemanager.cluster.adapter.in.rest.dto;

import java.util.Map;

public record ClusterSummaryResponse(
        long totalClusters,
        long connectedClusters,
        long totalNodes,
        long totalPods,
        long runningPods,
        double cpuUsagePercent,
        double memoryUsagePercent,
        Map<String, Long> countByStatus
) {}
