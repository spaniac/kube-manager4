package com.kubemanager.resource.adapter.out.rest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST client for communicating with km-cluster service.
 * Uses the internal API to fetch decrypted kubeconfig data.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterServiceClient {

    private final RestClient clusterRestClient;

    /**
     * Fetches all active cluster kubeconfigs from km-cluster's internal API.
     */
    public List<ClusterKubeconfigInfo> getAllActiveKubeconfigs() {
        try {
            var response = clusterRestClient.get()
                    .uri("/internal/v1/clusters/kubeconfigs")
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponseWrapper<List<ClusterKubeconfigInfo>>>() {});

            if (response != null && response.data() != null) {
                return response.data();
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("Failed to fetch cluster kubeconfigs from km-cluster: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Fetches the decrypted kubeconfig for a specific cluster.
     */
    public Optional<String> getKubeconfig(Long clusterId) {
        try {
            var response = clusterRestClient.get()
                    .uri("/internal/v1/clusters/{clusterId}/kubeconfig", clusterId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ApiResponseWrapper<String>>() {});

            if (response != null && response.data() != null) {
                return Optional.of(response.data());
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Failed to fetch kubeconfig for cluster {}: {}", clusterId, e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Mirrors the ApiResponse structure from km-common-core for deserialization.
     */
    public record ApiResponseWrapper<T>(
            T data,
            Map<String, Object> meta
    ) {}

    public record ClusterKubeconfigInfo(
            Long clusterId,
            String clusterName,
            String status,
            String kubeconfig
    ) {}
}
