package com.kubemanager.workspace.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class NamespaceBound extends DomainEvent {

    private final Long workspaceId;
    private final Long clusterId;
    private final String namespace;

    public NamespaceBound(Long workspaceId, Long clusterId, String namespace) {
        super();
        this.workspaceId = workspaceId;
        this.clusterId = clusterId;
        this.namespace = namespace;
    }

    @Override
    public String getEventType() {
        return "NAMESPACE_BOUND";
    }

    public Long getWorkspaceId() { return workspaceId; }
    public Long getClusterId() { return clusterId; }
    public String getNamespace() { return namespace; }
}
