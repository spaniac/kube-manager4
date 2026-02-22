package com.kubemanager.notification.adapter.in.kafka;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.notification.application.service.NotificationDispatchService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationKafkaConsumerTest {

    @Mock
    private NotificationDispatchService dispatchService;

    @InjectMocks
    private NotificationKafkaConsumer kafkaConsumer;

    @Test
    void handleEvent_shouldDelegateToDispatchService() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of("title", "Alert"));

        kafkaConsumer.handleEvent(event);

        verify(dispatchService).dispatch(event);
    }

    @Test
    void handleEvent_shouldNotThrow_whenDispatchFails() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of());

        doThrow(new RuntimeException("Dispatch error")).when(dispatchService).dispatch(any());

        // Should not throw - error is caught and logged
        kafkaConsumer.handleEvent(event);

        verify(dispatchService).dispatch(event);
    }

    @Test
    void handleEvent_shouldProcessEventWithNullPayload() {
        var event = new IntegrationEvent("evt-2", "auth.login", "km-auth",
                Instant.now(), null);

        kafkaConsumer.handleEvent(event);

        verify(dispatchService).dispatch(event);
    }

    @Test
    void handleEvent_shouldProcessDifferentEventTypes() {
        var monitorEvent = new IntegrationEvent("evt-1", "monitor.alert", "km-monitor",
                Instant.now(), Map.of());
        var clusterEvent = new IntegrationEvent("evt-2", "cluster.created", "km-cluster",
                Instant.now(), Map.of());

        kafkaConsumer.handleEvent(monitorEvent);
        kafkaConsumer.handleEvent(clusterEvent);

        verify(dispatchService).dispatch(monitorEvent);
        verify(dispatchService).dispatch(clusterEvent);
    }
}
