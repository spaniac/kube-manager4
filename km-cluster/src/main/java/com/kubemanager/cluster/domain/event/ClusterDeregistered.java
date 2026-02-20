package com.kubemanager.cluster.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class ClusterDeregistered extends DomainEvent {

    private final Long clusterId;
    private final String clusterName;

    public ClusterDeregistered(Long clusterId, String clusterName) {
        super();
        this.clusterId = clusterId;
        this.clusterName = clusterName;
    }

    @Override
    public String getEventType() {
        return "CLUSTER_DEREGISTERED";
    }

    public Long getClusterId() { return clusterId; }
    public String getClusterName() { return clusterName; }
}
