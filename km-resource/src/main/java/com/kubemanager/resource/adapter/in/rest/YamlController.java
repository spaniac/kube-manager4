package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.resource.adapter.in.rest.dto.*;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.ApplyYamlUseCase;
import com.kubemanager.resource.application.port.in.DryRunUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/k8s")
@RequiredArgsConstructor
public class YamlController {

    private final ApplyYamlUseCase applyYamlUseCase;
    private final DryRunUseCase dryRunUseCase;
    private final ResourceMapper resourceMapper;

    @PostMapping("/apply")
    public ApiResponse<List<ApplyResultResponse>> applyYaml(
            @PathVariable String clusterId,
            @Valid @RequestBody YamlRequest request) {
        var command = new ApplyYamlUseCase.ApplyYamlCommand(clusterId, request.yaml());
        var results = applyYamlUseCase.applyYaml(command);
        return ApiResponse.of(resourceMapper.toApplyResultResponseList(results));
    }

    @PostMapping("/dry-run")
    public ApiResponse<List<DryRunResultResponse>> dryRun(
            @PathVariable String clusterId,
            @Valid @RequestBody YamlRequest request) {
        var command = new DryRunUseCase.DryRunCommand(clusterId, request.yaml());
        var results = dryRunUseCase.dryRun(command);
        return ApiResponse.of(resourceMapper.toDryRunResultResponseList(results));
    }
}
