package com.kubemanager.devops.adapter.out.service;

import com.kubemanager.devops.application.port.out.ClusterServicePort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterServiceAdapter implements ClusterServicePort {

    private final RestClient clusterRestClient;

    @Override
    public boolean clusterExists(Long clusterId) {
        try {
            clusterRestClient.get()
                    .uri("/api/v1/clusters/{id}", clusterId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.warn("Cluster not found or service unavailable: clusterId={}, error={}", clusterId, e.getMessage());
            return false;
        }
    }

    @Override
    public String getClusterApiUrl(Long clusterId) {
        try {
            var response = clusterRestClient.get()
                    .uri("/api/v1/clusters/{id}", clusterId)
                    .retrieve()
                    .body(java.util.Map.class);

            if (response != null && response.get("data") != null) {
                @SuppressWarnings("unchecked")
                var data = (java.util.Map<String, Object>) response.get("data");
                return (String) data.get("apiServerUrl");
            }
            return null;
        } catch (Exception e) {
            log.warn("Failed to get cluster API URL: clusterId={}, error={}", clusterId, e.getMessage());
            return null;
        }
    }
}
