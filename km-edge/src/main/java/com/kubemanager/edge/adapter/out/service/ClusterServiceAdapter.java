package com.kubemanager.edge.adapter.out.service;

import com.kubemanager.edge.application.port.out.ClusterServicePort;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ClusterServiceAdapter implements ClusterServicePort {

    private final RestClient clusterRestClient;

    public ClusterServiceAdapter(@Qualifier("clusterRestClient") RestClient clusterRestClient) {
        this.clusterRestClient = clusterRestClient;
    }

    @Override
    public boolean clusterExists(Long clusterId) {
        try {
            clusterRestClient.get()
                    .uri("/api/v1/clusters/{clusterId}", clusterId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (Exception e) {
            log.warn("Cluster not found or unreachable: clusterId={}", clusterId, e);
            return false;
        }
    }
}
