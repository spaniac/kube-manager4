package com.kubemanager.common.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaPublisher {

    private final KafkaTemplate<String, IntegrationEvent> kafkaTemplate;

    public void publish(String topic, IntegrationEvent event) {
        log.debug("Publishing to Kafka: topic={}, eventType={}", topic, event.eventType());
        kafkaTemplate.send(topic, event.eventId(), event);
    }
}
