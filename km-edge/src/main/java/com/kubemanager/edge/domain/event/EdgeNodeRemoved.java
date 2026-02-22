package com.kubemanager.edge.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class EdgeNodeRemoved extends DomainEvent {

    private final String nodeName;
    private final Long clusterId;

    public EdgeNodeRemoved(String nodeName, Long clusterId) {
        super();
        this.nodeName = nodeName;
        this.clusterId = clusterId;
    }

    @Override
    public String getEventType() {
        return "EDGE_NODE_REMOVED";
    }

    public String getNodeName() { return nodeName; }
    public Long getClusterId() { return clusterId; }
}
