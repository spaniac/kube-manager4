package com.kubemanager.cluster.adapter.in.rest.dto;

import java.util.Map;

public record ClusterSummaryResponse(
        long totalClusters,
        long totalNodes,
        Map<String, Long> countByStatus
) {}
