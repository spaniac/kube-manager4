package com.kubemanager.logging.adapter.in.kafka;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaTopics;
import com.kubemanager.logging.application.service.AuditLogIngestionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuditLogKafkaConsumer {

    private final AuditLogIngestionService ingestionService;

    @KafkaListener(
            topics = {
                    KafkaTopics.AUTH_EVENTS,
                    KafkaTopics.CLUSTER_EVENTS,
                    KafkaTopics.RESOURCE_EVENTS,
                    KafkaTopics.WORKSPACE_EVENTS
            },
            groupId = "km-logging",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onEvent(IntegrationEvent event) {
        log.debug("Received event: type={}, source={}, id={}",
                event.eventType(), event.source(), event.eventId());
        ingestionService.ingest(event);
    }
}
