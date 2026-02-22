package com.kubemanager.auth.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.common.messaging.DomainEventConverter;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.common.messaging.KafkaPublisher;
import com.kubemanager.common.messaging.KafkaTopics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KafkaAuthPublisherTest {

    @Mock
    private KafkaPublisher kafkaPublisher;

    @Mock
    private DomainEventConverter converter;

    private KafkaAuthPublisher kafkaAuthPublisher;

    @BeforeEach
    void setUp() {
        kafkaAuthPublisher = new KafkaAuthPublisher(kafkaPublisher, converter);
    }

    @Test
    void shouldConvertAndPublishToAuthTopic() {
        DomainEvent domainEvent = new DomainEvent() {
            @Override
            public String getEventType() {
                return "USER_REGISTERED";
            }
        };

        IntegrationEvent integrationEvent = new IntegrationEvent(
            domainEvent.getEventId(),
            "USER_REGISTERED",
            "km-auth",
            Instant.now(),
            Map.of()
        );

        when(converter.convert(any(DomainEvent.class), eq("km-auth"))).thenReturn(integrationEvent);

        kafkaAuthPublisher.publish(domainEvent);

        verify(converter).convert(domainEvent, "km-auth");
        verify(kafkaPublisher).publish(KafkaTopics.AUTH_EVENTS, integrationEvent);
    }
}
