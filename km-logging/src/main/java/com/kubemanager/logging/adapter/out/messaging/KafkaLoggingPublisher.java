package com.kubemanager.logging.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.common.messaging.DomainEventConverter;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaPublisher;
import com.kubemanager.logging.application.port.out.LoggingEventPort;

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
public class KafkaLoggingPublisher implements LoggingEventPort {

    private static final String LOGGING_EVENTS_TOPIC = "km.logging.events";

    private final KafkaPublisher kafkaPublisher;
    private final DomainEventConverter converter;

    @Override
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = converter.convert(event, "km-logging");
        kafkaPublisher.publish(LOGGING_EVENTS_TOPIC, integrationEvent);
    }
}
