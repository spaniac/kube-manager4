package com.kubemanager.devops.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.PipelineRun;

public interface GetPipelineRunsUseCase {

    PageResponse<PipelineRun> listRuns(Long pipelineId, PageRequest pageRequest);

    PipelineRun getRunById(Long pipelineId, Long runId);
}
