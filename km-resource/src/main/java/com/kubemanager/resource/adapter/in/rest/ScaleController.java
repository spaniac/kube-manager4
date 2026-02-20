package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.resource.adapter.in.rest.dto.K8sResourceResponse;
import com.kubemanager.resource.adapter.in.rest.dto.ScaleRequest;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.ScaleResourceUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/k8s/namespaces/{ns}")
@RequiredArgsConstructor
public class ScaleController {

    private final ScaleResourceUseCase scaleResourceUseCase;
    private final ResourceMapper resourceMapper;

    @PutMapping("/deployments/{name}/scale")
    public ApiResponse<K8sResourceResponse> scaleDeployment(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String name,
            @Valid @RequestBody ScaleRequest request) {
        var command = new ScaleResourceUseCase.ScaleCommand(
                clusterId, ns, "deployments", name, request.replicas());
        var result = scaleResourceUseCase.scale(command);
        return ApiResponse.of(resourceMapper.toResponse(result));
    }

    @PutMapping("/statefulsets/{name}/scale")
    public ApiResponse<K8sResourceResponse> scaleStatefulSet(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String name,
            @Valid @RequestBody ScaleRequest request) {
        var command = new ScaleResourceUseCase.ScaleCommand(
                clusterId, ns, "statefulsets", name, request.replicas());
        var result = scaleResourceUseCase.scale(command);
        return ApiResponse.of(resourceMapper.toResponse(result));
    }
}
