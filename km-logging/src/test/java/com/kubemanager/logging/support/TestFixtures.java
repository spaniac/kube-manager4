package com.kubemanager.logging.support;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static java.util.Map.entry;

public class TestFixtures {

    public static AuditLog anAuditLog() {
        return new AuditLog(
                1L,
                100L,
                "admin",
                1L,
                "dev-cluster",
                AuditAction.CREATE,
                "Deployment",
                "my-app",
                "default",
                "{\"replicas\":3}",
                200,
                "192.168.1.1",
                "kubectl/1.28",
                UUID.randomUUID().toString(),
                150,
                Instant.now()
        );
    }

    public static AuditLog anAuditLog(Long id, AuditAction action) {
        return new AuditLog(
                id,
                100L,
                "admin",
                1L,
                "dev-cluster",
                action,
                "Deployment",
                "my-app",
                "default",
                null,
                200,
                "192.168.1.1",
                "kubectl/1.28",
                UUID.randomUUID().toString(),
                100,
                Instant.now()
        );
    }

    public static IntegrationEvent anIntegrationEvent(String eventType) {
        return new IntegrationEvent(
                UUID.randomUUID().toString(),
                eventType,
                "km-resource",
                Instant.now(),
                Map.ofEntries(
                        entry("userId", (Object) 100L),
                        entry("username", (Object) "admin"),
                        entry("clusterId", (Object) 1L),
                        entry("clusterName", (Object) "dev-cluster"),
                        entry("resourceType", (Object) "Deployment"),
                        entry("resourceName", (Object) "my-app"),
                        entry("namespace", (Object) "default"),
                        entry("responseCode", (Object) 200),
                        entry("ipAddress", (Object) "192.168.1.1"),
                        entry("userAgent", (Object) "kubectl/1.28"),
                        entry("durationMs", (Object) 150)
                )
        );
    }

    public static IntegrationEvent anIntegrationEvent(String eventType, Map<String, Object> payload) {
        return new IntegrationEvent(
                UUID.randomUUID().toString(),
                eventType,
                "km-resource",
                Instant.now(),
                payload
        );
    }
}
