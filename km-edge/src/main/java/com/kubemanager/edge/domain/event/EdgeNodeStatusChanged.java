package com.kubemanager.edge.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class EdgeNodeStatusChanged extends DomainEvent {

    private final String nodeName;
    private final Long clusterId;
    private final String previousStatus;
    private final String currentStatus;

    public EdgeNodeStatusChanged(String nodeName, Long clusterId,
                                  String previousStatus, String currentStatus) {
        super();
        this.nodeName = nodeName;
        this.clusterId = clusterId;
        this.previousStatus = previousStatus;
        this.currentStatus = currentStatus;
    }

    @Override
    public String getEventType() {
        return "EDGE_NODE_STATUS_CHANGED";
    }

    public String getNodeName() { return nodeName; }
    public Long getClusterId() { return clusterId; }
    public String getPreviousStatus() { return previousStatus; }
    public String getCurrentStatus() { return currentStatus; }
}
