package com.kubemanager.cluster.adapter.in.rest.dto;

import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;

import java.time.Instant;
import java.util.Map;

public record ClusterResponse(
        Long id,
        String name,
        String displayName,
        String description,
        ClusterType type,
        ClusterConnectionType connectionType,
        String apiServerUrl,
        ClusterStatus status,
        String version,
        int nodeCount,
        Instant lastHeartbeatAt,
        Map<String, String> labels,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt
) {}
