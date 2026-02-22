package com.kubemanager.devops.application.port.in;

import com.kubemanager.devops.domain.model.PipelineRun;

import java.util.Map;

public interface RunPipelineUseCase {

    record RunPipelineCommand(
            Long pipelineId,
            Map<String, String> params,
            Long createdBy
    ) {}

    PipelineRun run(RunPipelineCommand command);
}
