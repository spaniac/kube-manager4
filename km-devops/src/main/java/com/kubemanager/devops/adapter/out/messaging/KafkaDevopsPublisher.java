package com.kubemanager.devops.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.common.messaging.DomainEventConverter;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaPublisher;
import com.kubemanager.common.messaging.KafkaTopics;
import com.kubemanager.devops.application.port.out.DevopsEventPort;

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
public class KafkaDevopsPublisher implements DevopsEventPort {

    private final KafkaPublisher kafkaPublisher;
    private final DomainEventConverter converter;

    @Override
    public void publish(DomainEvent event) {
        IntegrationEvent integrationEvent = converter.convert(event, "km-devops");
        kafkaPublisher.publish(KafkaTopics.DEVOPS_EVENTS, integrationEvent);
    }
}
