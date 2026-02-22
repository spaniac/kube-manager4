package com.kubemanager.logging.adapter.in.rest.dto;

import com.kubemanager.logging.domain.model.AuditAction;

import java.time.Instant;

public record AuditLogSearchRequest(
        Long userId,
        String username,
        Long clusterId,
        AuditAction action,
        String resourceType,
        Instant startTime,
        Instant endTime
) {}
