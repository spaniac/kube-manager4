package com.kubemanager.devops.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class PipelineRunStarted extends DomainEvent {

    private final Long pipelineId;
    private final Long runId;
    private final String runName;

    public PipelineRunStarted(Long pipelineId, Long runId, String runName) {
        super();
        this.pipelineId = pipelineId;
        this.runId = runId;
        this.runName = runName;
    }

    @Override
    public String getEventType() {
        return "PipelineRunStarted";
    }

    public Long getPipelineId() { return pipelineId; }
    public Long getRunId() { return runId; }
    public String getRunName() { return runName; }
}
