package com.kubemanager.logging.application.service;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.logging.application.port.out.AuditLogPersistencePort;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditLogIngestionService {

    private final AuditLogPersistencePort persistencePort;

    @Transactional
    public void ingest(IntegrationEvent event) {
        try {
            AuditLog auditLog = mapToAuditLog(event);
            persistencePort.save(auditLog);
            log.debug("Audit log ingested: eventType={}, source={}", event.eventType(), event.source());
        } catch (Exception e) {
            log.error("Failed to ingest audit log: eventType={}, source={}, error={}",
                    event.eventType(), event.source(), e.getMessage(), e);
        }
    }

    private AuditLog mapToAuditLog(IntegrationEvent event) {
        Map<String, Object> payload = event.payload();

        AuditAction action = mapEventTypeToAction(event.eventType());
        String resourceType = getStringValue(payload, "resourceType");
        String resourceName = getStringValue(payload, "resourceName");
        String namespace = getStringValue(payload, "namespace");
        Long userId = getLongValue(payload, "userId");
        String username = getStringValue(payload, "username");
        Long clusterId = getLongValue(payload, "clusterId");
        String clusterName = getStringValue(payload, "clusterName");
        String requestBody = getStringValue(payload, "requestBody");
        Integer responseCode = getIntegerValue(payload, "responseCode");
        String ipAddress = getStringValue(payload, "ipAddress");
        String userAgent = getStringValue(payload, "userAgent");
        String traceId = getStringValue(payload, "traceId");
        Integer durationMs = getIntegerValue(payload, "durationMs");

        return new AuditLog(
                null,
                userId,
                username,
                clusterId,
                clusterName,
                action,
                resourceType,
                resourceName,
                namespace,
                requestBody,
                responseCode,
                ipAddress,
                userAgent,
                traceId,
                durationMs,
                event.timestamp() != null ? event.timestamp() : Instant.now()
        );
    }

    private AuditAction mapEventTypeToAction(String eventType) {
        if (eventType == null) {
            return AuditAction.CREATE;
        }
        return switch (eventType) {
            case "UserLoggedIn" -> AuditAction.LOGIN;
            case "UserLoggedOut" -> AuditAction.LOGOUT;
            case "LoginFailed" -> AuditAction.LOGIN_FAILED;
            case "ClusterRegistered" -> AuditAction.REGISTER;
            case "ClusterDeregistered" -> AuditAction.DEREGISTER;
            case "ClusterUpdated" -> AuditAction.UPDATE;
            case "ClusterStatusChanged" -> AuditAction.UPDATE;
            case "ResourceCreated" -> AuditAction.CREATE;
            case "ResourceUpdated" -> AuditAction.UPDATE;
            case "ResourceDeleted" -> AuditAction.DELETE;
            case "ResourceApplied" -> AuditAction.APPLY;
            case "ResourceScaled" -> AuditAction.SCALE;
            case "ResourceRolledBack" -> AuditAction.ROLLBACK;
            case "PodExec" -> AuditAction.EXEC;
            case "WorkspaceCreated" -> AuditAction.CREATE;
            case "WorkspaceDeleted" -> AuditAction.DELETE;
            case "WorkspaceMemberAdded" -> AuditAction.CREATE;
            case "NamespaceBound" -> AuditAction.CREATE;
            default -> AuditAction.CREATE;
        };
    }

    private String getStringValue(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        return value != null ? value.toString() : null;
    }

    private Long getLongValue(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        if (value == null) return null;
        if (value instanceof Number number) return number.longValue();
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer getIntegerValue(Map<String, Object> payload, String key) {
        Object value = payload.get(key);
        if (value == null) return null;
        if (value instanceof Number number) return number.intValue();
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
