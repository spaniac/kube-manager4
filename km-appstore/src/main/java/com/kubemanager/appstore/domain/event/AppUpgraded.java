package com.kubemanager.appstore.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class AppUpgraded extends DomainEvent {

    private final String releaseName;
    private final String chartName;
    private final String fromVersion;
    private final String toVersion;
    private final Long clusterId;
    private final String namespace;
    private final int revision;

    public AppUpgraded(String releaseName, String chartName, String fromVersion,
                       String toVersion, Long clusterId, String namespace, int revision) {
        super();
        this.releaseName = releaseName;
        this.chartName = chartName;
        this.fromVersion = fromVersion;
        this.toVersion = toVersion;
        this.clusterId = clusterId;
        this.namespace = namespace;
        this.revision = revision;
    }

    @Override
    public String getEventType() {
        return "APP_UPGRADED";
    }

    public String getReleaseName() { return releaseName; }
    public String getChartName() { return chartName; }
    public String getFromVersion() { return fromVersion; }
    public String getToVersion() { return toVersion; }
    public Long getClusterId() { return clusterId; }
    public String getNamespace() { return namespace; }
    public int getRevision() { return revision; }
}
