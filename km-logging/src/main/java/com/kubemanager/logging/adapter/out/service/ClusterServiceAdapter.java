package com.kubemanager.logging.adapter.out.service;

import com.kubemanager.logging.application.port.out.ClusterServicePort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterServiceAdapter implements ClusterServicePort {

    private final RestClient clusterRestClient;

    @Override
    public Optional<ClusterInfo> getCluster(Long clusterId) {
        try {
            var response = clusterRestClient.get()
                    .uri("/api/v1/clusters/{id}", clusterId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (response == null || response.get("data") == null) {
                return Optional.empty();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) response.get("data");

            Long id = data.get("id") instanceof Number n ? n.longValue() : null;
            String name = data.get("name") != null ? data.get("name").toString() : null;
            String kubeconfig = data.get("kubeconfig") != null ? data.get("kubeconfig").toString() : null;

            return Optional.of(new ClusterInfo(id, name, kubeconfig));
        } catch (Exception e) {
            log.warn("Failed to get cluster info: clusterId={}, error={}", clusterId, e.getMessage());
            return Optional.empty();
        }
    }
}
