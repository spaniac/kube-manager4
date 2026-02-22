package com.kubemanager.logging.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.logging.adapter.in.rest.dto.PodLogResponse;
import com.kubemanager.logging.application.port.out.ClusterServicePort;
import com.kubemanager.logging.application.port.out.KubernetesPodLogPort;
import com.kubemanager.logging.domain.exception.LoggingErrorCode;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/logging/clusters/{clusterId}/namespaces/{namespace}/pods/{podName}/logs")
@RequiredArgsConstructor
public class PodLogController {

    private final ClusterServicePort clusterServicePort;
    private final KubernetesPodLogPort kubernetesPodLogPort;

    @GetMapping
    public ResponseEntity<ApiResponse<PodLogResponse>> getPodLogs(
            @PathVariable Long clusterId,
            @PathVariable String namespace,
            @PathVariable String podName,
            @RequestParam(required = false) String container,
            @RequestParam(required = false) Integer tailLines,
            @RequestParam(required = false) Integer sinceSeconds) {

        var clusterInfo = clusterServicePort.getCluster(clusterId)
                .orElseThrow(() -> new NotFoundException(LoggingErrorCode.CLUSTER_NOT_FOUND));

        String logs = kubernetesPodLogPort.getPodLogs(
                clusterInfo.kubeconfig(), namespace, podName,
                container, tailLines, sinceSeconds);

        return ResponseEntity.ok(ApiResponse.of(new PodLogResponse(logs)));
    }
}
