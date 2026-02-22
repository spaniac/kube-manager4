package com.kubemanager.logging.adapter.in.rest.dto;

import com.kubemanager.logging.domain.model.AuditAction;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Long userId,
        String username,
        Long clusterId,
        String clusterName,
        AuditAction action,
        String resourceType,
        String resourceName,
        String namespace,
        String requestBody,
        Integer responseCode,
        String ipAddress,
        String userAgent,
        String traceId,
        Integer durationMs,
        Instant createdAt
) {}
