package com.kubemanager.edge.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.common.messaging.DomainEventConverter;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaPublisher;
import com.kubemanager.common.messaging.KafkaTopics;
import com.kubemanager.edge.application.port.out.EdgeEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Primary
@Profile("!test")
@Slf4j
@RequiredArgsConstructor
public class KafkaEdgePublisher implements EdgeEventPort {

    private final KafkaPublisher kafkaPublisher;
    private final DomainEventConverter converter;

    @Override
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = converter.convert(event, "km-edge");
        kafkaPublisher.publish(KafkaTopics.EDGE_EVENTS, integrationEvent);
    }
}
