package com.kubemanager.cluster.adapter.in.rest;

import com.kubemanager.cluster.application.port.in.GetClusterKubeconfigUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterKubeconfigUseCase.ClusterKubeconfigInfo;
import com.kubemanager.common.core.dto.ApiResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Internal API for service-to-service communication.
 * Provides access to cluster kubeconfig data for other KubeManager services.
 * This endpoint should NOT be exposed through the gateway to external clients.
 */
@RestController
@RequestMapping("/internal/v1/clusters")
@RequiredArgsConstructor
public class InternalClusterController {

    private final GetClusterKubeconfigUseCase getClusterKubeconfigUseCase;

    @GetMapping("/kubeconfigs")
    public ResponseEntity<ApiResponse<List<ClusterKubeconfigInfo>>> getAllActiveKubeconfigs() {
        var kubeconfigs = getClusterKubeconfigUseCase.getAllActiveKubeconfigs();
        return ResponseEntity.ok(ApiResponse.of(kubeconfigs));
    }

    @GetMapping("/{clusterId}/kubeconfig")
    public ResponseEntity<ApiResponse<String>> getKubeconfig(@PathVariable Long clusterId) {
        var kubeconfig = getClusterKubeconfigUseCase.getKubeconfig(clusterId);
        return ResponseEntity.ok(ApiResponse.of(kubeconfig));
    }
}
