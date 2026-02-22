package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.ManagePipelineUseCase;
import com.kubemanager.devops.application.port.out.PipelinePersistencePort;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineSource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class PipelineService implements ManagePipelineUseCase {

    private final PipelinePersistencePort persistencePort;

    @Override
    @Transactional
    public Pipeline create(CreatePipelineCommand command) {
        if (persistencePort.existsByNameAndWorkspaceId(command.name(), command.workspaceId())) {
            throw new ConflictException(DevopsErrorCode.PIPELINE_NAME_DUPLICATE);
        }

        var source = new PipelineSource(
                command.gitRepoId(),
                command.gitBranch(),
                command.pipelineFilePath()
        );

        var pipeline = new Pipeline(
                null,
                command.name(),
                command.description(),
                command.workspaceId(),
                command.clusterId(),
                command.namespace(),
                command.pipelineType(),
                source,
                command.triggerType(),
                null,
                null,
                true,
                command.createdBy(),
                Instant.now(),
                Instant.now(),
                null
        );

        Pipeline saved = persistencePort.save(pipeline);
        log.info("Pipeline created: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Pipeline getById(Long id) {
        return findActivePipeline(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Pipeline> list(PageRequest pageRequest, Long workspaceId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), workspaceId);
    }

    @Override
    @Transactional
    public Pipeline update(UpdatePipelineCommand command) {
        var pipeline = findActivePipeline(command.id());

        var source = new PipelineSource(
                command.gitRepoId() != null ? command.gitRepoId() : (pipeline.source() != null ? pipeline.source().gitRepoId() : null),
                command.gitBranch() != null ? command.gitBranch() : (pipeline.source() != null ? pipeline.source().gitBranch() : null),
                command.pipelineFilePath() != null ? command.pipelineFilePath() : (pipeline.source() != null ? pipeline.source().pipelineFilePath() : null)
        );

        var updated = new Pipeline(
                pipeline.id(),
                command.name() != null ? command.name() : pipeline.name(),
                command.description() != null ? command.description() : pipeline.description(),
                pipeline.workspaceId(),
                pipeline.clusterId(),
                pipeline.namespace(),
                pipeline.pipelineType(),
                source,
                command.triggerType() != null ? command.triggerType() : pipeline.triggerType(),
                pipeline.lastRunStatus(),
                pipeline.lastRunAt(),
                command.isEnabled(),
                pipeline.createdBy(),
                pipeline.createdAt(),
                Instant.now(),
                pipeline.deletedAt()
        );

        Pipeline saved = persistencePort.save(updated);
        log.info("Pipeline updated: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var pipeline = findActivePipeline(id);
        persistencePort.softDelete(id);
        log.info("Pipeline deleted: id={}, name={}", pipeline.id(), pipeline.name());
    }

    private Pipeline findActivePipeline(Long id) {
        return persistencePort.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.PIPELINE_NOT_FOUND));
    }
}
