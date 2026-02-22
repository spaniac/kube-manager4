package com.kubemanager.common.messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.Map;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KafkaPublisherTest {

    @Mock
    private KafkaTemplate<String, IntegrationEvent> kafkaTemplate;

    private KafkaPublisher kafkaPublisher;

    @BeforeEach
    void setUp() {
        kafkaPublisher = new KafkaPublisher(kafkaTemplate);
    }

    @Test
    void shouldSendEventToKafka() {
        IntegrationEvent event = new IntegrationEvent(
            "event-id-1",
            "USER_REGISTERED",
            "km-auth",
            Instant.now(),
            Map.of()
        );

        kafkaPublisher.publish(KafkaTopics.AUTH_EVENTS, event);

        verify(kafkaTemplate).send(KafkaTopics.AUTH_EVENTS, "event-id-1", event);
    }

    @Test
    void shouldSendToCorrectTopic() {
        IntegrationEvent event = new IntegrationEvent(
            "event-id-2",
            "CLUSTER_CREATED",
            "km-cluster",
            Instant.now(),
            Map.of()
        );

        kafkaPublisher.publish(KafkaTopics.CLUSTER_EVENTS, event);

        verify(kafkaTemplate).send(KafkaTopics.CLUSTER_EVENTS, "event-id-2", event);
    }
}
