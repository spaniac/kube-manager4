package com.kubemanager.edge.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class DeviceStatusChanged extends DomainEvent {

    private final String deviceName;
    private final String namespace;
    private final Long clusterId;
    private final String previousStatus;
    private final String currentStatus;

    public DeviceStatusChanged(String deviceName, String namespace, Long clusterId,
                                String previousStatus, String currentStatus) {
        super();
        this.deviceName = deviceName;
        this.namespace = namespace;
        this.clusterId = clusterId;
        this.previousStatus = previousStatus;
        this.currentStatus = currentStatus;
    }

    @Override
    public String getEventType() {
        return "DEVICE_STATUS_CHANGED";
    }

    public String getDeviceName() { return deviceName; }
    public String getNamespace() { return namespace; }
    public Long getClusterId() { return clusterId; }
    public String getPreviousStatus() { return previousStatus; }
    public String getCurrentStatus() { return currentStatus; }
}
