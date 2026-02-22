package com.kubemanager.cluster.adapter.out.messaging;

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
class KafkaClusterPublisherTest {

    @Mock
    private KafkaPublisher kafkaPublisher;

    @Mock
    private DomainEventConverter converter;

    private KafkaClusterPublisher kafkaClusterPublisher;

    @BeforeEach
    void setUp() {
        kafkaClusterPublisher = new KafkaClusterPublisher(kafkaPublisher, converter);
    }

    @Test
    void shouldConvertAndPublishToClusterTopic() {
        DomainEvent domainEvent = new DomainEvent() {
            @Override
            public String getEventType() {
                return "CLUSTER_CREATED";
            }
        };

        IntegrationEvent integrationEvent = new IntegrationEvent(
            domainEvent.getEventId(),
            "CLUSTER_CREATED",
            "km-cluster",
            Instant.now(),
            Map.of()
        );

        when(converter.convert(any(DomainEvent.class), eq("km-cluster"))).thenReturn(integrationEvent);

        kafkaClusterPublisher.publish(domainEvent);

        verify(converter).convert(domainEvent, "km-cluster");
        verify(kafkaPublisher).publish(KafkaTopics.CLUSTER_EVENTS, integrationEvent);
    }
}
