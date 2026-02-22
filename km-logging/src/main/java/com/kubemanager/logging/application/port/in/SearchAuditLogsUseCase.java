package com.kubemanager.logging.application.port.in;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;

import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface SearchAuditLogsUseCase {

    PageResponse<AuditLog> search(AuditLogSearchQuery query, Pageable pageable);

    record AuditLogSearchQuery(
            Long userId,
            String username,
            Long clusterId,
            AuditAction action,
            String resourceType,
            Instant startTime,
            Instant endTime
    ) {}
}
