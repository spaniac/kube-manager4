package com.kubemanager.appstore.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class AppInstalled extends DomainEvent {

    private final String releaseName;
    private final String chartName;
    private final String chartVersion;
    private final Long clusterId;
    private final String namespace;
    private final Long installedBy;

    public AppInstalled(String releaseName, String chartName, String chartVersion,
                        Long clusterId, String namespace, Long installedBy) {
        super();
        this.releaseName = releaseName;
        this.chartName = chartName;
        this.chartVersion = chartVersion;
        this.clusterId = clusterId;
        this.namespace = namespace;
        this.installedBy = installedBy;
    }

    @Override
    public String getEventType() {
        return "APP_INSTALLED";
    }

    public String getReleaseName() { return releaseName; }
    public String getChartName() { return chartName; }
    public String getChartVersion() { return chartVersion; }
    public Long getClusterId() { return clusterId; }
    public String getNamespace() { return namespace; }
    public Long getInstalledBy() { return installedBy; }
}
