package com.kubemanager.logging.application.service;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.logging.application.port.out.AuditLogPersistencePort;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;
import com.kubemanager.logging.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogIngestionServiceTest {

    @Mock
    private AuditLogPersistencePort persistencePort;

    @InjectMocks
    private AuditLogIngestionService ingestionService;

    @Captor
    private ArgumentCaptor<AuditLog> auditLogCaptor;

    @Test
    void ingest_shouldSaveAuditLog_fromResourceCreatedEvent() {
        var event = TestFixtures.anIntegrationEvent("ResourceCreated");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        var saved = auditLogCaptor.getValue();
        assertThat(saved.action()).isEqualTo(AuditAction.CREATE);
        assertThat(saved.username()).isEqualTo("admin");
        assertThat(saved.resourceType()).isEqualTo("Deployment");
        assertThat(saved.resourceName()).isEqualTo("my-app");
        assertThat(saved.namespace()).isEqualTo("default");
        assertThat(saved.id()).isNull();
    }

    @Test
    void ingest_shouldMapUserLoggedIn_toLoginAction() {
        var event = TestFixtures.anIntegrationEvent("UserLoggedIn");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.LOGIN);
    }

    @Test
    void ingest_shouldMapUserLoggedOut_toLogoutAction() {
        var event = TestFixtures.anIntegrationEvent("UserLoggedOut");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.LOGOUT);
    }

    @Test
    void ingest_shouldMapLoginFailed_toLoginFailedAction() {
        var event = TestFixtures.anIntegrationEvent("LoginFailed");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.LOGIN_FAILED);
    }

    @Test
    void ingest_shouldMapClusterRegistered_toRegisterAction() {
        var event = TestFixtures.anIntegrationEvent("ClusterRegistered");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.REGISTER);
    }

    @Test
    void ingest_shouldMapResourceDeleted_toDeleteAction() {
        var event = TestFixtures.anIntegrationEvent("ResourceDeleted");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.DELETE);
    }

    @Test
    void ingest_shouldMapPodExec_toExecAction() {
        var event = TestFixtures.anIntegrationEvent("PodExec");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.EXEC);
    }

    @Test
    void ingest_shouldMapResourceScaled_toScaleAction() {
        var event = TestFixtures.anIntegrationEvent("ResourceScaled");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.SCALE);
    }

    @Test
    void ingest_shouldDefaultToCreateAction_forUnknownEventType() {
        var event = TestFixtures.anIntegrationEvent("SomeUnknownEvent");
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.CREATE);
    }

    @Test
    void ingest_shouldDefaultToCreateAction_whenEventTypeIsNull() {
        var event = TestFixtures.anIntegrationEvent(null, Map.of("userId", 1L));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().action()).isEqualTo(AuditAction.CREATE);
    }

    @Test
    void ingest_shouldExtractPayloadFields() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", 42L);
        payload.put("username", "testuser");
        payload.put("clusterId", 5L);
        payload.put("clusterName", "prod-cluster");
        payload.put("resourceType", "Service");
        payload.put("resourceName", "api-svc");
        payload.put("namespace", "production");
        payload.put("requestBody", "{\"port\":8080}");
        payload.put("responseCode", 201);
        payload.put("ipAddress", "10.0.0.1");
        payload.put("userAgent", "dashboard/2.0");
        payload.put("traceId", "trace-abc");
        payload.put("durationMs", 250);

        var event = TestFixtures.anIntegrationEvent("ResourceCreated", payload);
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        var saved = auditLogCaptor.getValue();
        assertThat(saved.userId()).isEqualTo(42L);
        assertThat(saved.username()).isEqualTo("testuser");
        assertThat(saved.clusterId()).isEqualTo(5L);
        assertThat(saved.clusterName()).isEqualTo("prod-cluster");
        assertThat(saved.resourceType()).isEqualTo("Service");
        assertThat(saved.resourceName()).isEqualTo("api-svc");
        assertThat(saved.namespace()).isEqualTo("production");
        assertThat(saved.requestBody()).isEqualTo("{\"port\":8080}");
        assertThat(saved.responseCode()).isEqualTo(201);
        assertThat(saved.ipAddress()).isEqualTo("10.0.0.1");
        assertThat(saved.userAgent()).isEqualTo("dashboard/2.0");
        assertThat(saved.traceId()).isEqualTo("trace-abc");
        assertThat(saved.durationMs()).isEqualTo(250);
    }

    @Test
    void ingest_shouldHandleMissingPayloadFields() {
        var event = TestFixtures.anIntegrationEvent("ResourceCreated", Map.of());
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        var saved = auditLogCaptor.getValue();
        assertThat(saved.userId()).isNull();
        assertThat(saved.username()).isNull();
        assertThat(saved.clusterId()).isNull();
        assertThat(saved.resourceType()).isNull();
    }

    @Test
    void ingest_shouldUseEventTimestamp_whenPresent() {
        var eventTime = Instant.parse("2024-06-15T10:30:00Z");
        var event = new IntegrationEvent("evt-1", "ResourceCreated", "test",
                eventTime, Map.of());
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ingestionService.ingest(event);

        verify(persistencePort).save(auditLogCaptor.capture());
        assertThat(auditLogCaptor.getValue().createdAt()).isEqualTo(eventTime);
    }

    @Test
    void ingest_shouldNotThrow_whenPersistenceFails() {
        var event = TestFixtures.anIntegrationEvent("ResourceCreated");
        when(persistencePort.save(any())).thenThrow(new RuntimeException("DB error"));

        ingestionService.ingest(event);

        verify(persistencePort).save(any());
    }
}
