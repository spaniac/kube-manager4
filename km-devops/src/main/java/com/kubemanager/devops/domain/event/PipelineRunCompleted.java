package com.kubemanager.devops.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class PipelineRunCompleted extends DomainEvent {

    private final Long pipelineId;
    private final Long runId;
    private final String runName;
    private final String status;

    public PipelineRunCompleted(Long pipelineId, Long runId, String runName, String status) {
        super();
        this.pipelineId = pipelineId;
        this.runId = runId;
        this.runName = runName;
        this.status = status;
    }

    @Override
    public String getEventType() {
        return "PipelineRunCompleted";
    }

    public Long getPipelineId() { return pipelineId; }
    public Long getRunId() { return runId; }
    public String getRunName() { return runName; }
    public String getStatus() { return status; }
}
