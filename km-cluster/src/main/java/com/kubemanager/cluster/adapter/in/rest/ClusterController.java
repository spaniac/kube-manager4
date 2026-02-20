package com.kubemanager.cluster.adapter.in.rest;

import com.kubemanager.cluster.adapter.in.rest.dto.ClusterResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.ClusterSummaryResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.RegisterClusterRequest;
import com.kubemanager.cluster.adapter.in.rest.dto.UpdateClusterRequest;
import com.kubemanager.cluster.adapter.in.rest.mapper.ClusterDtoMapper;
import com.kubemanager.cluster.application.port.in.DeregisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterSummaryUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterUseCase;
import com.kubemanager.cluster.application.port.in.HealthCheckUseCase;
import com.kubemanager.cluster.application.port.in.ListClustersUseCase;
import com.kubemanager.cluster.application.port.in.RegisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.UpdateClusterUseCase;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.security.rbac.PlatformRole;
import com.kubemanager.common.security.rbac.RequireRole;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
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

@RestController
@RequestMapping("/api/v1/clusters")
@RequiredArgsConstructor
public class ClusterController {

    private final RegisterClusterUseCase registerClusterUseCase;
    private final DeregisterClusterUseCase deregisterClusterUseCase;
    private final GetClusterUseCase getClusterUseCase;
    private final ListClustersUseCase listClustersUseCase;
    private final UpdateClusterUseCase updateClusterUseCase;
    private final HealthCheckUseCase healthCheckUseCase;
    private final GetClusterSummaryUseCase getClusterSummaryUseCase;
    private final ClusterDtoMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ClusterResponse>>> listClusters(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) ClusterStatus status,
            @RequestParam(required = false) ClusterType type,
            @RequestParam(required = false) String labelKey,
            @RequestParam(required = false) String labelValue) {

        var result = listClustersUseCase.list(pageRequest, status, type, labelKey, labelValue);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.ofPage(mapped));
    }

    @PostMapping
    @RequireRole({PlatformRole.PLATFORM_ADMIN})
    public ResponseEntity<ApiResponse<ClusterResponse>> registerCluster(
            @Valid @RequestBody RegisterClusterRequest request) {

        var command = mapper.toCommand(request);
        var cluster = registerClusterUseCase.register(command);
        var response = mapper.toResponse(cluster);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(response));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ClusterSummaryResponse>> getClusterSummary() {
        var summary = getClusterSummaryUseCase.getSummary();
        var response = mapper.toSummaryResponse(summary);
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/{clusterId}")
    public ResponseEntity<ApiResponse<ClusterResponse>> getCluster(
            @PathVariable Long clusterId) {

        var cluster = getClusterUseCase.getById(clusterId);
        var response = mapper.toResponse(cluster);
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PutMapping("/{clusterId}")
    @RequireRole({PlatformRole.PLATFORM_ADMIN, PlatformRole.CLUSTER_ADMIN})
    public ResponseEntity<ApiResponse<ClusterResponse>> updateCluster(
            @PathVariable Long clusterId,
            @Valid @RequestBody UpdateClusterRequest request) {

        var command = new UpdateClusterUseCase.UpdateClusterCommand(
                clusterId, request.displayName(), request.description(), request.labels());
        var cluster = updateClusterUseCase.update(command);
        var response = mapper.toResponse(cluster);
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @DeleteMapping("/{clusterId}")
    @RequireRole({PlatformRole.PLATFORM_ADMIN})
    public ResponseEntity<Void> deregisterCluster(
            @PathVariable Long clusterId) {

        deregisterClusterUseCase.deregister(clusterId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{clusterId}/health-check")
    @RequireRole({PlatformRole.PLATFORM_ADMIN, PlatformRole.CLUSTER_ADMIN})
    public ResponseEntity<ApiResponse<ClusterResponse>> healthCheck(
            @PathVariable Long clusterId) {

        var cluster = healthCheckUseCase.checkHealth(clusterId);
        var response = mapper.toResponse(cluster);
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}
