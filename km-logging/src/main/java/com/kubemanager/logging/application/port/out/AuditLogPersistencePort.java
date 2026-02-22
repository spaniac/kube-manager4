package com.kubemanager.logging.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase.HistogramBucket;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase.AuditLogSearchQuery;
import com.kubemanager.logging.domain.model.AuditLog;

import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AuditLogPersistencePort {

    AuditLog save(AuditLog auditLog);

    Optional<AuditLog> findById(Long id);

    PageResponse<AuditLog> search(AuditLogSearchQuery query, Pageable pageable);

    List<HistogramBucket> countByInterval(Instant startTime, Instant endTime, String interval);
}
