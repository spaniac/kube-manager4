package com.kubemanager.monitor.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

import java.util.Map;

public class AlertResolved extends DomainEvent {

    private final Long ruleId;
    private final String ruleName;
    private final Long clusterId;
    private final String severity;
    private final Map<String, String> labels;

    public AlertResolved(Long ruleId, String ruleName, Long clusterId,
                         String severity, Map<String, String> labels) {
        super();
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.clusterId = clusterId;
        this.severity = severity;
        this.labels = labels;
    }

    @Override
    public String getEventType() {
        return "ALERT_RESOLVED";
    }

    public Long getRuleId() { return ruleId; }
    public String getRuleName() { return ruleName; }
    public Long getClusterId() { return clusterId; }
    public String getSeverity() { return severity; }
    public Map<String, String> getLabels() { return labels; }
}
