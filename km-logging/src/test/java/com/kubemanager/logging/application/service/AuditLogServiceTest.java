package com.kubemanager.logging.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase.HistogramBucket;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase.AuditLogSearchQuery;
import com.kubemanager.logging.application.port.out.AuditLogPersistencePort;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;
import com.kubemanager.logging.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogPersistencePort persistencePort;

    @InjectMocks
    private AuditLogService auditLogService;

    @Test
    void search_shouldDelegateToPort() {
        var query = new AuditLogSearchQuery(null, null, null, null, null, null, null);
        var pageable = PageRequest.of(0, 20);
        var auditLog = TestFixtures.anAuditLog();
        var pageResponse = new PageResponse<>(List.of(auditLog), 0, 20, 1L, 1, false, false);

        when(persistencePort.search(query, pageable)).thenReturn(pageResponse);

        var result = auditLogService.search(query, pageable);

        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0)).isEqualTo(auditLog);
        verify(persistencePort).search(query, pageable);
    }

    @Test
    void search_shouldPassFilters() {
        var query = new AuditLogSearchQuery(100L, "admin", 1L, AuditAction.CREATE, "Deployment", null, null);
        var pageable = PageRequest.of(0, 10);
        PageResponse<AuditLog> pageResponse = new PageResponse<>(List.of(), 0, 10, 0L, 0, false, false);

        when(persistencePort.search(query, pageable)).thenReturn(pageResponse);

        var result = auditLogService.search(query, pageable);

        assertThat(result.items()).isEmpty();
        verify(persistencePort).search(query, pageable);
    }

    @Test
    void getById_shouldReturnAuditLog_whenExists() {
        var auditLog = TestFixtures.anAuditLog();
        when(persistencePort.findById(1L)).thenReturn(Optional.of(auditLog));

        var result = auditLogService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.action()).isEqualTo(AuditAction.CREATE);
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> auditLogService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getHistogram_shouldDelegateToPort() {
        var start = Instant.parse("2024-01-01T00:00:00Z");
        var end = Instant.parse("2024-01-02T00:00:00Z");
        var buckets = List.of(
                new HistogramBucket(Instant.parse("2024-01-01T00:00:00Z"), 5),
                new HistogramBucket(Instant.parse("2024-01-01T01:00:00Z"), 3)
        );

        when(persistencePort.countByInterval(start, end, "hour")).thenReturn(buckets);

        var result = auditLogService.getHistogram(start, end, "hour");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).count()).isEqualTo(5);
        assertThat(result.get(1).count()).isEqualTo(3);
        verify(persistencePort).countByInterval(start, end, "hour");
    }
}
