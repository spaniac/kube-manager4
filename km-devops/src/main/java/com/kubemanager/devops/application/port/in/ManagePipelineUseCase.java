package com.kubemanager.devops.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineType;
import com.kubemanager.devops.domain.model.TriggerType;

public interface ManagePipelineUseCase {

    record CreatePipelineCommand(
            String name,
            String description,
            Long workspaceId,
            Long clusterId,
            String namespace,
            PipelineType pipelineType,
            Long gitRepoId,
            String gitBranch,
            String pipelineFilePath,
            TriggerType triggerType,
            Long createdBy
    ) {}

    record UpdatePipelineCommand(
            Long id,
            String name,
            String description,
            Long gitRepoId,
            String gitBranch,
            String pipelineFilePath,
            TriggerType triggerType,
            boolean isEnabled
    ) {}

    Pipeline create(CreatePipelineCommand command);

    Pipeline getById(Long id);

    PageResponse<Pipeline> list(PageRequest pageRequest, Long workspaceId);

    Pipeline update(UpdatePipelineCommand command);

    void delete(Long id);
}
