package com.kubemanager.notification.adapter.in.kafka;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaTopics;
import com.kubemanager.notification.application.service.NotificationDispatchService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotificationKafkaConsumer {

    private final NotificationDispatchService dispatchService;

    @KafkaListener(
            topics = {
                    KafkaTopics.MONITOR_ALERTS,
                    KafkaTopics.CLUSTER_EVENTS,
                    KafkaTopics.AUTH_EVENTS,
                    KafkaTopics.RESOURCE_EVENTS,
                    KafkaTopics.WORKSPACE_EVENTS
            },
            groupId = "km-notification",
            autoStartup = "${spring.kafka.bootstrap-servers:false}"
    )
    public void handleEvent(IntegrationEvent event) {
        log.info("Received event: type={}, source={}, eventId={}",
                event.eventType(), event.source(), event.eventId());
        try {
            dispatchService.dispatch(event);
        } catch (Exception e) {
            log.error("Failed to process event: type={}, source={}, error={}",
                    event.eventType(), event.source(), e.getMessage(), e);
        }
    }
}
