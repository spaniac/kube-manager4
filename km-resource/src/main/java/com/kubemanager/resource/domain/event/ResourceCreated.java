package com.kubemanager.resource.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class ResourceCreated extends DomainEvent {

    private final String clusterId;
    private final String namespace;
    private final String resourceType;
    private final String resourceName;

    public ResourceCreated(String clusterId, String namespace, String resourceType, String resourceName) {
        super();
        this.clusterId = clusterId;
        this.namespace = namespace;
        this.resourceType = resourceType;
        this.resourceName = resourceName;
    }

    @Override
    public String getEventType() {
        return "RESOURCE_CREATED";
    }

    public String getClusterId() { return clusterId; }
    public String getNamespace() { return namespace; }
    public String getResourceType() { return resourceType; }
    public String getResourceName() { return resourceName; }
}
