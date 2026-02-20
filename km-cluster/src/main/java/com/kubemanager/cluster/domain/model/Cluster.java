package com.kubemanager.cluster.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record Cluster(
        Long id,
        String name,
        String displayName,
        String description,
        ClusterType type,
        ClusterConnectionType connectionType,
        String kubeconfigEncrypted,
        String apiServerUrl,
        ClusterStatus status,
        String version,
        int nodeCount,
        Instant lastHeartbeatAt,
        Map<String, Object> metadata,
        Long createdBy,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt,
        int versionNum,
        List<Map.Entry<String, String>> labels
) {

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public boolean isConnected() {
        return status == ClusterStatus.CONNECTED;
    }

    public Cluster withStatus(ClusterStatus newStatus) {
        return new Cluster(id, name, displayName, description, type, connectionType,
                kubeconfigEncrypted, apiServerUrl, newStatus, version, nodeCount,
                lastHeartbeatAt, metadata, createdBy, createdAt, updatedAt, deletedAt,
                versionNum, labels);
    }

    public Cluster withHealthInfo(ClusterStatus newStatus, String newVersion, int newNodeCount) {
        return new Cluster(id, name, displayName, description, type, connectionType,
                kubeconfigEncrypted, apiServerUrl, newStatus, newVersion, newNodeCount,
                Instant.now(), metadata, createdBy, createdAt, updatedAt, deletedAt,
                versionNum, labels);
    }
}
