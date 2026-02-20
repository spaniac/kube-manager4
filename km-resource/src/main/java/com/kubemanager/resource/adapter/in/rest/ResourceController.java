package com.kubemanager.resource.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.resource.adapter.in.rest.dto.*;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clusters/{clusterId}/k8s")
@RequiredArgsConstructor
public class ResourceController {

    private final ListResourcesUseCase listResourcesUseCase;
    private final GetResourceUseCase getResourceUseCase;
    private final CreateResourceUseCase createResourceUseCase;
    private final UpdateResourceUseCase updateResourceUseCase;
    private final DeleteResourceUseCase deleteResourceUseCase;
    private final ResourceMapper resourceMapper;

    // --- Namespace endpoints ---

    @GetMapping("/namespaces")
    public ApiResponse<List<K8sResourceResponse>> listNamespaces(
            @PathVariable String clusterId) {
        var resources = listResourcesUseCase.listNamespaces(clusterId);
        return ApiResponse.of(resourceMapper.toResponseList(resources));
    }

    @PostMapping("/namespaces")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<K8sResourceResponse> createNamespace(
            @PathVariable String clusterId,
            @Valid @RequestBody CreateResourceRequest request) {
        var created = createResourceUseCase.createNamespace(clusterId, request.manifest());
        return ApiResponse.of(resourceMapper.toResponse(created));
    }

    // --- Cluster-scoped resource endpoints ---

    @GetMapping("/persistent-volumes")
    public ApiResponse<List<K8sResourceResponse>> listPersistentVolumes(
            @PathVariable String clusterId) {
        var resources = listResourcesUseCase.listClusterScopedResources(clusterId, "persistent-volumes");
        return ApiResponse.of(resourceMapper.toResponseList(resources));
    }

    @GetMapping("/storage-classes")
    public ApiResponse<List<K8sResourceResponse>> listStorageClasses(
            @PathVariable String clusterId) {
        var resources = listResourcesUseCase.listClusterScopedResources(clusterId, "storage-classes");
        return ApiResponse.of(resourceMapper.toResponseList(resources));
    }

    @GetMapping("/cluster-roles")
    public ApiResponse<List<K8sResourceResponse>> listClusterRoles(
            @PathVariable String clusterId) {
        var resources = listResourcesUseCase.listClusterScopedResources(clusterId, "cluster-roles");
        return ApiResponse.of(resourceMapper.toResponseList(resources));
    }

    // --- Namespace-scoped resource CRUD ---

    @GetMapping("/namespaces/{ns}/{resource}")
    public ApiResponse<List<K8sResourceResponse>> listResources(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String resource,
            @RequestParam(required = false) String labelSelector,
            @RequestParam(required = false) String fieldSelector) {
        var command = new ListResourcesUseCase.ListResourcesCommand(
                clusterId, ns, resource, labelSelector, fieldSelector);
        var resources = listResourcesUseCase.listResources(command);
        return ApiResponse.of(resourceMapper.toResponseList(resources));
    }

    @PostMapping("/namespaces/{ns}/{resource}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<K8sResourceResponse> createResource(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String resource,
            @Valid @RequestBody CreateResourceRequest request) {
        var command = new CreateResourceUseCase.CreateResourceCommand(
                clusterId, ns, resource, request.manifest());
        var created = createResourceUseCase.createResource(command);
        return ApiResponse.of(resourceMapper.toResponse(created));
    }

    @GetMapping("/namespaces/{ns}/{resource}/{name}")
    public ApiResponse<K8sResourceResponse> getResource(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String resource,
            @PathVariable String name) {
        var command = new GetResourceUseCase.GetResourceCommand(clusterId, ns, resource, name);
        var result = getResourceUseCase.getResource(command);
        return ApiResponse.of(resourceMapper.toResponse(result));
    }

    @PutMapping("/namespaces/{ns}/{resource}/{name}")
    public ApiResponse<K8sResourceResponse> updateResource(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String resource,
            @PathVariable String name,
            @Valid @RequestBody UpdateResourceRequest request) {
        var command = new UpdateResourceUseCase.UpdateResourceCommand(
                clusterId, ns, resource, name, request.manifest());
        var updated = updateResourceUseCase.updateResource(command);
        return ApiResponse.of(resourceMapper.toResponse(updated));
    }

    @DeleteMapping("/namespaces/{ns}/{resource}/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteResource(
            @PathVariable String clusterId,
            @PathVariable String ns,
            @PathVariable String resource,
            @PathVariable String name) {
        var command = new DeleteResourceUseCase.DeleteResourceCommand(
                clusterId, ns, resource, name);
        deleteResourceUseCase.deleteResource(command);
    }
}
