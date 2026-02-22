package com.kubemanager.devops.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.CreatePipelineRequest;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineResponse;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineRunResponse;
import com.kubemanager.devops.adapter.in.rest.dto.RunPipelineRequest;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.CancelPipelineRunUseCase;
import com.kubemanager.devops.application.port.in.GetPipelineRunsUseCase;
import com.kubemanager.devops.application.port.in.ManagePipelineUseCase;
import com.kubemanager.devops.application.port.in.RunPipelineUseCase;
import com.kubemanager.devops.application.port.in.StreamRunLogsUseCase;
import com.kubemanager.devops.domain.model.PipelineType;
import com.kubemanager.devops.domain.model.TriggerType;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/devops/pipelines")
@RequiredArgsConstructor
public class PipelineController {

    private final ManagePipelineUseCase managePipelineUseCase;
    private final RunPipelineUseCase runPipelineUseCase;
    private final CancelPipelineRunUseCase cancelPipelineRunUseCase;
    private final GetPipelineRunsUseCase getPipelineRunsUseCase;
    private final StreamRunLogsUseCase streamRunLogsUseCase;
    private final DevopsRestMapper mapper;

    @PostMapping
    public ResponseEntity<ApiResponse<PipelineResponse>> create(
            @Valid @RequestBody CreatePipelineRequest request) {

        var command = new ManagePipelineUseCase.CreatePipelineCommand(
                request.name(),
                request.description(),
                request.workspaceId(),
                request.clusterId(),
                request.namespace(),
                request.pipelineType() != null ? PipelineType.valueOf(request.pipelineType()) : PipelineType.TEKTON,
                request.gitRepoId(),
                request.gitBranch(),
                request.pipelineFilePath(),
                request.triggerType() != null ? TriggerType.valueOf(request.triggerType()) : TriggerType.MANUAL,
                request.createdBy()
        );

        var pipeline = managePipelineUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(pipeline)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PipelineResponse>>> list(
            @RequestParam(required = false) Long workspaceId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String search) {

        var pageRequest = new PageRequest(page, size, sort, search);
        var result = managePipelineUseCase.list(pageRequest, workspaceId);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.of(mapped));
    }

    @GetMapping("/{pipelineId}")
    public ResponseEntity<ApiResponse<PipelineResponse>> getById(@PathVariable Long pipelineId) {
        var pipeline = managePipelineUseCase.getById(pipelineId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(pipeline)));
    }

    @PutMapping("/{pipelineId}")
    public ResponseEntity<ApiResponse<PipelineResponse>> update(
            @PathVariable Long pipelineId,
            @RequestBody CreatePipelineRequest request) {

        var command = new ManagePipelineUseCase.UpdatePipelineCommand(
                pipelineId,
                request.name(),
                request.description(),
                request.gitRepoId(),
                request.gitBranch(),
                request.pipelineFilePath(),
                request.triggerType() != null ? TriggerType.valueOf(request.triggerType()) : null,
                true
        );

        var pipeline = managePipelineUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(pipeline)));
    }

    @DeleteMapping("/{pipelineId}")
    public ResponseEntity<Void> delete(@PathVariable Long pipelineId) {
        managePipelineUseCase.delete(pipelineId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{pipelineId}/runs")
    public ResponseEntity<ApiResponse<PipelineRunResponse>> run(
            @PathVariable Long pipelineId,
            @RequestBody(required = false) RunPipelineRequest request) {

        var params = request != null && request.params() != null ? request.params() : Map.<String, String>of();
        var command = new RunPipelineUseCase.RunPipelineCommand(pipelineId, params, null);
        var run = runPipelineUseCase.run(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(run)));
    }

    @GetMapping("/{pipelineId}/runs")
    public ResponseEntity<ApiResponse<PageResponse<PipelineRunResponse>>> listRuns(
            @PathVariable Long pipelineId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String sort) {

        var pageRequest = new PageRequest(page, size, sort, null);
        var result = getPipelineRunsUseCase.listRuns(pipelineId, pageRequest);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(), result.size(), result.totalItems(),
                result.totalPages(), result.hasNext(), result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.of(mapped));
    }

    @GetMapping("/{pipelineId}/runs/{runId}")
    public ResponseEntity<ApiResponse<PipelineRunResponse>> getRunById(
            @PathVariable Long pipelineId,
            @PathVariable Long runId) {

        var run = getPipelineRunsUseCase.getRunById(pipelineId, runId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(run)));
    }

    @PostMapping("/{pipelineId}/runs/{runId}/cancel")
    public ResponseEntity<Void> cancelRun(
            @PathVariable Long pipelineId,
            @PathVariable Long runId) {

        cancelPipelineRunUseCase.cancel(pipelineId, runId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{pipelineId}/runs/{runId}/logs", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamRunLogs(
            @PathVariable Long pipelineId,
            @PathVariable Long runId,
            @RequestParam(required = false) String taskName) {

        return streamRunLogsUseCase.streamLogs(pipelineId, runId, taskName);
    }
}
