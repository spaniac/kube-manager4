package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.PipelineRun;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PipelineRunPersistencePort {

    PipelineRun save(PipelineRun pipelineRun);

    Optional<PipelineRun> findById(Long id);

    Optional<PipelineRun> findByIdAndPipelineId(Long id, Long pipelineId);

    PageResponse<PipelineRun> findByPipelineId(Long pipelineId, Pageable pageable);
}
