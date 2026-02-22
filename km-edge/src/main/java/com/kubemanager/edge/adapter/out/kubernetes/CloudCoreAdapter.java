package com.kubemanager.edge.adapter.out.kubernetes;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.edge.application.port.out.CloudCorePort;

import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeCondition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@Slf4j
public class CloudCoreAdapter implements CloudCorePort {

    private static final String EDGE_NODE_LABEL = "node-role.kubernetes.io/edge";
    private static final long TOKEN_VALIDITY_HOURS = 24;

    private final ClusterClientRegistry clusterClientRegistry;
    private final String cloudCoreAddress;

    public CloudCoreAdapter(
            ClusterClientRegistry clusterClientRegistry,
            @Value("${km.edge.cloud-core-address:localhost:10000}") String cloudCoreAddress) {
        this.clusterClientRegistry = clusterClientRegistry;
        this.cloudCoreAddress = cloudCoreAddress;
    }

    @Override
    public OnboardingToken generateToken(Long clusterId) {
        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(TOKEN_VALIDITY_HOURS * 3600);

        log.info("Generated onboarding token for clusterId={}, expires={}", clusterId, expiresAt);
        return new OnboardingToken(token, expiresAt, cloudCoreAddress);
    }

    @Override
    public CloudStreamStatus getCloudStreamStatus(Long clusterId) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var edgeNodes = client.nodes()
                .withLabel(EDGE_NODE_LABEL)
                .list()
                .getItems();

        int totalNodes = edgeNodes.size();
        int connectedNodes = (int) edgeNodes.stream()
                .filter(this::isNodeReady)
                .count();

        return new CloudStreamStatus(
                connectedNodes > 0,
                cloudCoreAddress,
                connectedNodes,
                totalNodes
        );
    }

    private boolean isNodeReady(Node node) {
        if (node.getStatus() == null || node.getStatus().getConditions() == null) {
            return false;
        }
        return node.getStatus().getConditions().stream()
                .filter(c -> "Ready".equals(c.getType()))
                .map(NodeCondition::getStatus)
                .anyMatch("True"::equals);
    }
}
