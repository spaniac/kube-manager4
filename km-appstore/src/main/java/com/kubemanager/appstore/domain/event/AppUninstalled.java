package com.kubemanager.appstore.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class AppUninstalled extends DomainEvent {

    private final String releaseName;
    private final String chartName;
    private final Long clusterId;
    private final String namespace;

    public AppUninstalled(String releaseName, String chartName,
                          Long clusterId, String namespace) {
        super();
        this.releaseName = releaseName;
        this.chartName = chartName;
        this.clusterId = clusterId;
        this.namespace = namespace;
    }

    @Override
    public String getEventType() {
        return "APP_UNINSTALLED";
    }

    public String getReleaseName() { return releaseName; }
    public String getChartName() { return chartName; }
    public Long getClusterId() { return clusterId; }
    public String getNamespace() { return namespace; }
}
