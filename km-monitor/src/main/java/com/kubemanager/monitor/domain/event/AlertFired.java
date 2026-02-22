package com.kubemanager.monitor.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

import java.util.Map;

public class AlertFired extends DomainEvent {

    private final Long ruleId;
    private final String ruleName;
    private final Long clusterId;
    private final String severity;
    private final String message;
    private final Map<String, String> labels;

    public AlertFired(Long ruleId, String ruleName, Long clusterId,
                      String severity, String message, Map<String, String> labels) {
        super();
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.clusterId = clusterId;
        this.severity = severity;
        this.message = message;
        this.labels = labels;
    }

    @Override
    public String getEventType() {
        return "ALERT_FIRED";
    }

    public Long getRuleId() { return ruleId; }
    public String getRuleName() { return ruleName; }
    public Long getClusterId() { return clusterId; }
    public String getSeverity() { return severity; }
    public String getMessage() { return message; }
    public Map<String, String> getLabels() { return labels; }
}
