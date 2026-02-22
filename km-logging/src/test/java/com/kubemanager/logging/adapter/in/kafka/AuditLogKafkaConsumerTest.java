package com.kubemanager.logging.adapter.in.kafka;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.logging.application.service.AuditLogIngestionService;
import com.kubemanager.logging.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AuditLogKafkaConsumerTest {

    @Mock
    private AuditLogIngestionService ingestionService;

    @InjectMocks
    private AuditLogKafkaConsumer kafkaConsumer;

    @Test
    void onEvent_shouldDelegateToIngestionService() {
        var event = TestFixtures.anIntegrationEvent("ResourceCreated");

        kafkaConsumer.onEvent(event);

        verify(ingestionService).ingest(event);
    }

    @Test
    void onEvent_shouldProcessAuthEvent() {
        var event = TestFixtures.anIntegrationEvent("UserLoggedIn");

        kafkaConsumer.onEvent(event);

        verify(ingestionService).ingest(event);
    }

    @Test
    void onEvent_shouldProcessClusterEvent() {
        var event = TestFixtures.anIntegrationEvent("ClusterRegistered");

        kafkaConsumer.onEvent(event);

        verify(ingestionService).ingest(event);
    }

    @Test
    void onEvent_shouldProcessWorkspaceEvent() {
        var event = TestFixtures.anIntegrationEvent("WorkspaceCreated");

        kafkaConsumer.onEvent(event);

        verify(ingestionService).ingest(event);
    }
}
