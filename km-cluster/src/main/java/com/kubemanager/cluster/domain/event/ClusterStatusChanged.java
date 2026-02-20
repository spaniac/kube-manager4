package com.kubemanager.cluster.domain.event;

import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.common.core.event.DomainEvent;

public class ClusterStatusChanged extends DomainEvent {

    private final Long clusterId;
    private final ClusterStatus previousStatus;
    private final ClusterStatus newStatus;
    private final String reason;

    public ClusterStatusChanged(Long clusterId, ClusterStatus previousStatus,
                                ClusterStatus newStatus, String reason) {
        super();
        this.clusterId = clusterId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.reason = reason;
    }

    @Override
    public String getEventType() {
        return "CLUSTER_STATUS_CHANGED";
    }

    public Long getClusterId() { return clusterId; }
    public ClusterStatus getPreviousStatus() { return previousStatus; }
    public ClusterStatus getNewStatus() { return newStatus; }
    public String getReason() { return reason; }
}
