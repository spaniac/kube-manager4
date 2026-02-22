package com.kubemanager.workspace.adapter.out.service;

import com.kubemanager.workspace.application.port.out.ClusterServicePort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
}
