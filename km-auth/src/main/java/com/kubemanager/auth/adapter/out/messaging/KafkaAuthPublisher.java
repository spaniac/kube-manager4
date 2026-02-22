package com.kubemanager.auth.adapter.out.messaging;

import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.common.messaging.DomainEventConverter;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaPublisher;
import com.kubemanager.common.messaging.KafkaTopics;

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
public class KafkaAuthPublisher implements AuthEventPort {

    private final KafkaPublisher kafkaPublisher;
    private final DomainEventConverter converter;

    @Override
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = converter.convert(event, "km-auth");
        kafkaPublisher.publish(KafkaTopics.AUTH_EVENTS, integrationEvent);
    }
}
