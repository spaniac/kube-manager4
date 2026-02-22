package com.kubemanager.logging.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.logging.application.port.in.GetAuditLogUseCase;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase;
import com.kubemanager.logging.application.port.out.AuditLogPersistencePort;
import com.kubemanager.logging.domain.exception.LoggingErrorCode;
import com.kubemanager.logging.domain.model.AuditLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuditLogService implements SearchAuditLogsUseCase, GetAuditLogUseCase, GetLogHistogramUseCase {

    private final AuditLogPersistencePort persistencePort;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLog> search(AuditLogSearchQuery query, Pageable pageable) {
        return persistencePort.search(query, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public AuditLog getById(Long id) {
        return persistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(LoggingErrorCode.AUDIT_LOG_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistogramBucket> getHistogram(Instant startTime, Instant endTime, String interval) {
        return persistencePort.countByInterval(startTime, endTime, interval);
    }
}
