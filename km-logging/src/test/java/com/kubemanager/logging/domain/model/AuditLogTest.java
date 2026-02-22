package com.kubemanager.logging.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AuditLogTest {

    @Test
    void shouldCreateAuditLogWithAllFields() {
        var now = Instant.now();
        var auditLog = new AuditLog(
                1L, 100L, "admin", 1L, "dev-cluster",
                AuditAction.CREATE, "Deployment", "my-app", "default",
                "{\"replicas\":3}", 200, "192.168.1.1", "kubectl/1.28",
                "trace-123", 150, now
        );

        assertThat(auditLog.id()).isEqualTo(1L);
        assertThat(auditLog.userId()).isEqualTo(100L);
        assertThat(auditLog.username()).isEqualTo("admin");
        assertThat(auditLog.clusterId()).isEqualTo(1L);
        assertThat(auditLog.clusterName()).isEqualTo("dev-cluster");
        assertThat(auditLog.action()).isEqualTo(AuditAction.CREATE);
        assertThat(auditLog.resourceType()).isEqualTo("Deployment");
        assertThat(auditLog.resourceName()).isEqualTo("my-app");
        assertThat(auditLog.namespace()).isEqualTo("default");
        assertThat(auditLog.requestBody()).isEqualTo("{\"replicas\":3}");
        assertThat(auditLog.responseCode()).isEqualTo(200);
        assertThat(auditLog.ipAddress()).isEqualTo("192.168.1.1");
        assertThat(auditLog.userAgent()).isEqualTo("kubectl/1.28");
        assertThat(auditLog.traceId()).isEqualTo("trace-123");
        assertThat(auditLog.durationMs()).isEqualTo(150);
        assertThat(auditLog.createdAt()).isEqualTo(now);
    }

    @Test
    void shouldCreateAuditLogWithNullableFields() {
        var auditLog = new AuditLog(
                null, null, null, null, null,
                AuditAction.LOGIN, null, null, null,
                null, null, null, null,
                null, null, Instant.now()
        );

        assertThat(auditLog.id()).isNull();
        assertThat(auditLog.userId()).isNull();
        assertThat(auditLog.action()).isEqualTo(AuditAction.LOGIN);
        assertThat(auditLog.createdAt()).isNotNull();
    }

    @Test
    void shouldSupportEquality() {
        var now = Instant.now();
        var log1 = new AuditLog(1L, 100L, "admin", 1L, "cluster",
                AuditAction.DELETE, "Pod", "nginx", "default",
                null, 200, null, null, null, null, now);
        var log2 = new AuditLog(1L, 100L, "admin", 1L, "cluster",
                AuditAction.DELETE, "Pod", "nginx", "default",
                null, 200, null, null, null, null, now);

        assertThat(log1).isEqualTo(log2);
        assertThat(log1.hashCode()).isEqualTo(log2.hashCode());
    }

    @Test
    void shouldNotBeEqual_whenFieldsDiffer() {
        var now = Instant.now();
        var log1 = new AuditLog(1L, 100L, "admin", 1L, "cluster",
                AuditAction.CREATE, "Pod", "nginx", "default",
                null, 200, null, null, null, null, now);
        var log2 = new AuditLog(2L, 100L, "admin", 1L, "cluster",
                AuditAction.CREATE, "Pod", "nginx", "default",
                null, 200, null, null, null, null, now);

        assertThat(log1).isNotEqualTo(log2);
    }
}
