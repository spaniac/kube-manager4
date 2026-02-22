package com.kubemanager.devops.application.port.in;

public interface CancelPipelineRunUseCase {

    void cancel(Long pipelineId, Long runId);
}
