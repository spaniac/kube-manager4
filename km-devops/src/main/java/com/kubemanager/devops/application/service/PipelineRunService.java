package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.common.core.exception.ValidationException;
import com.kubemanager.devops.application.port.in.CancelPipelineRunUseCase;
import com.kubemanager.devops.application.port.in.GetPipelineRunsUseCase;
import com.kubemanager.devops.application.port.in.RunPipelineUseCase;
import com.kubemanager.devops.application.port.in.StreamRunLogsUseCase;
import com.kubemanager.devops.application.port.out.DevopsEventPort;
import com.kubemanager.devops.application.port.out.KubernetesLogPort;
import com.kubemanager.devops.application.port.out.KubernetesTektonPort;
import com.kubemanager.devops.application.port.out.PipelinePersistencePort;
import com.kubemanager.devops.application.port.out.PipelineRunPersistencePort;
import com.kubemanager.devops.domain.event.PipelineRunStarted;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineRun;
import com.kubemanager.devops.domain.model.PipelineStatus;
import com.kubemanager.devops.domain.model.TriggerType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class PipelineRunService implements RunPipelineUseCase, CancelPipelineRunUseCase,
        GetPipelineRunsUseCase, StreamRunLogsUseCase {

    private final PipelinePersistencePort pipelinePersistencePort;
    private final PipelineRunPersistencePort runPersistencePort;
    private final KubernetesTektonPort tektonPort;
    private final KubernetesLogPort logPort;
    private final DevopsEventPort eventPort;

    @Override
    @Transactional
    public PipelineRun run(RunPipelineCommand command) {
        var pipeline = findActivePipeline(command.pipelineId());

        if (!pipeline.isEnabled()) {
            throw new ValidationException(DevopsErrorCode.PIPELINE_DISABLED);
        }

        String runName = tektonPort.createPipelineRun(
                pipeline.clusterId(), pipeline.namespace(), pipeline.name(), command.params());

        var pipelineRun = new PipelineRun(
                null,
                pipeline.id(),
                runName,
                PipelineStatus.RUNNING,
                TriggerType.MANUAL,
                Map.of(),
                command.params() != null ? command.params() : Map.of(),
                Instant.now(),
                null,
                null,
                command.createdBy()
        );

        PipelineRun saved = runPersistencePort.save(pipelineRun);

        var updatedPipeline = new Pipeline(
                pipeline.id(), pipeline.name(), pipeline.description(), pipeline.workspaceId(),
                pipeline.clusterId(), pipeline.namespace(), pipeline.pipelineType(), pipeline.source(),
                pipeline.triggerType(), PipelineStatus.RUNNING, Instant.now(), pipeline.isEnabled(),
                pipeline.createdBy(), pipeline.createdAt(), Instant.now(), pipeline.deletedAt()
        );
        pipelinePersistencePort.save(updatedPipeline);

        eventPort.publish(new PipelineRunStarted(pipeline.id(), saved.id(), runName));
        log.info("Pipeline run started: pipelineId={}, runId={}, runName={}", pipeline.id(), saved.id(), runName);
        return saved;
    }

    @Override
    @Transactional
    public void cancel(Long pipelineId, Long runId) {
        var pipeline = findActivePipeline(pipelineId);
        var pipelineRun = runPersistencePort.findByIdAndPipelineId(runId, pipelineId)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.PIPELINE_RUN_NOT_FOUND));

        tektonPort.cancelPipelineRun(pipeline.clusterId(), pipeline.namespace(), pipelineRun.runName());

        var cancelled = new PipelineRun(
                pipelineRun.id(), pipelineRun.pipelineId(), pipelineRun.runName(),
                PipelineStatus.CANCELLED, pipelineRun.triggerType(), pipelineRun.triggerInfo(),
                pipelineRun.params(), pipelineRun.startedAt(), Instant.now(), null, pipelineRun.createdBy()
        );
        runPersistencePort.save(cancelled);
        log.info("Pipeline run cancelled: runId={}, runName={}", runId, pipelineRun.runName());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<PipelineRun> listRuns(Long pipelineId, PageRequest pageRequest) {
        findActivePipeline(pipelineId);
        return runPersistencePort.findByPipelineId(pipelineId, pageRequest.toSpringPageable());
    }

    @Override
    @Transactional(readOnly = true)
    public PipelineRun getRunById(Long pipelineId, Long runId) {
        return runPersistencePort.findByIdAndPipelineId(runId, pipelineId)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.PIPELINE_RUN_NOT_FOUND));
    }

    @Override
    public Flux<String> streamLogs(Long pipelineId, Long runId, String taskName) {
        var pipeline = findActivePipeline(pipelineId);
        var pipelineRun = runPersistencePort.findByIdAndPipelineId(runId, pipelineId)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.PIPELINE_RUN_NOT_FOUND));

        return logPort.streamTaskRunLogs(pipeline.clusterId(), pipeline.namespace(),
                pipelineRun.runName(), taskName);
    }

    private Pipeline findActivePipeline(Long id) {
        return pipelinePersistencePort.findById(id)
                .filter(p -> !p.isDeleted())
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.PIPELINE_NOT_FOUND));
    }
}
