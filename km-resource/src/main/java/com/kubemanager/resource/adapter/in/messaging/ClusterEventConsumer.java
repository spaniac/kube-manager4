package com.kubemanager.resource.adapter.in.messaging;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaTopics;
import com.kubemanager.resource.adapter.out.rest.ClusterServiceClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Listens to cluster events from km-cluster via Kafka.
 * Dynamically registers/deregisters K8s clients in the local ClusterClientRegistry.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterEventConsumer {

    private final ClusterClientRegistry clusterClientRegistry;
    private final ClusterServiceClient clusterServiceClient;

    @KafkaListener(
            topics = KafkaTopics.CLUSTER_EVENTS,
            groupId = "km-resource",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onClusterEvent(IntegrationEvent event) {
        log.debug("Received cluster event: type={}, id={}", event.eventType(), event.eventId());

        switch (event.eventType()) {
            case "CLUSTER_REGISTERED" -> handleClusterRegistered(event);
            case "CLUSTER_DEREGISTERED" -> handleClusterDeregistered(event);
            default -> log.debug("Ignoring cluster event type: {}", event.eventType());
        }
    }

    private void handleClusterRegistered(IntegrationEvent event) {
        Long clusterId = extractClusterId(event);
        if (clusterId == null) {
            log.warn("CLUSTER_REGISTERED event missing clusterId, skipping");
            return;
        }

        log.info("Processing CLUSTER_REGISTERED event for cluster {}", clusterId);

        clusterServiceClient.getKubeconfig(clusterId).ifPresentOrElse(
                kubeconfig -> {
                    try {
                        clusterClientRegistry.register(String.valueOf(clusterId), kubeconfig);
                        log.info("Cluster {} registered in local registry via event", clusterId);
                    } catch (Exception e) {
                        log.error("Failed to register cluster {} from event: {}", clusterId, e.getMessage());
                    }
                },
                () -> log.warn("Could not fetch kubeconfig for cluster {} from km-cluster", clusterId)
        );
    }

    private void handleClusterDeregistered(IntegrationEvent event) {
        Long clusterId = extractClusterId(event);
        if (clusterId == null) {
            log.warn("CLUSTER_DEREGISTERED event missing clusterId, skipping");
            return;
        }

        log.info("Processing CLUSTER_DEREGISTERED event for cluster {}", clusterId);
        clusterClientRegistry.deregister(String.valueOf(clusterId));
        log.info("Cluster {} deregistered from local registry via event", clusterId);
    }

    private Long extractClusterId(IntegrationEvent event) {
        Object value = event.payload() != null ? event.payload().get("clusterId") : null;
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            log.warn("Invalid clusterId value in event payload: {}", value);
            return null;
        }
    }
}
