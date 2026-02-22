package com.kubemanager.edge.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class EdgeNodeOnboarded extends DomainEvent {

    private final String nodeName;
    private final Long clusterId;
    private final String region;

    public EdgeNodeOnboarded(String nodeName, Long clusterId, String region) {
        super();
        this.nodeName = nodeName;
        this.clusterId = clusterId;
        this.region = region;
    }

    @Override
    public String getEventType() {
        return "EDGE_NODE_ONBOARDED";
    }

    public String getNodeName() { return nodeName; }
    public Long getClusterId() { return clusterId; }
    public String getRegion() { return region; }
}
