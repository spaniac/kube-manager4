package com.kubemanager.logging.adapter.in.rest;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.common.web.advice.GlobalExceptionHandler;
import com.kubemanager.logging.adapter.in.rest.dto.AuditLogResponse;
import com.kubemanager.logging.adapter.in.rest.dto.HistogramBucketResponse;
import com.kubemanager.logging.adapter.in.rest.mapper.LoggingRestMapper;
import com.kubemanager.logging.application.port.in.GetAuditLogUseCase;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase.HistogramBucket;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase;
import com.kubemanager.logging.domain.exception.LoggingErrorCode;
import com.kubemanager.logging.domain.model.AuditAction;
import com.kubemanager.logging.domain.model.AuditLog;
import com.kubemanager.logging.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    private MockMvc mockMvc;

    @Mock private SearchAuditLogsUseCase searchAuditLogsUseCase;
    @Mock private GetAuditLogUseCase getAuditLogUseCase;
    @Mock private GetLogHistogramUseCase getLogHistogramUseCase;
    @Mock private LoggingRestMapper mapper;

    @InjectMocks
    private AuditLogController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void searchAuditLogs_shouldReturn200() throws Exception {
        var auditLog = TestFixtures.anAuditLog();
        var pageResponse = new PageResponse<>(List.of(auditLog), 0, 20, 1L, 1, false, false);
        var response = new AuditLogResponse(
                1L, 100L, "admin", 1L, "dev-cluster",
                AuditAction.CREATE, "Deployment", "my-app", "default",
                null, 200, "192.168.1.1", "kubectl/1.28", null, 150, Instant.now()
        );

        when(searchAuditLogsUseCase.search(any(), any())).thenReturn(pageResponse);
        when(mapper.toResponse(auditLog)).thenReturn(response);

        mockMvc.perform(get("/api/v1/audit-logs")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());
    }

    @Test
    void searchAuditLogs_shouldReturn200_withFilters() throws Exception {
        PageResponse<AuditLog> pageResponse = new PageResponse<>(List.of(), 0, 20, 0L, 0, false, false);

        when(searchAuditLogsUseCase.search(any(), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/audit-logs")
                        .param("page", "1")
                        .param("size", "20")
                        .param("userId", "100")
                        .param("action", "CREATE")
                        .param("resourceType", "Deployment"))
                .andExpect(status().isOk());
    }

    @Test
    void getAuditLog_shouldReturn200_whenExists() throws Exception {
        var auditLog = TestFixtures.anAuditLog();
        var response = new AuditLogResponse(
                1L, 100L, "admin", 1L, "dev-cluster",
                AuditAction.CREATE, "Deployment", "my-app", "default",
                null, 200, "192.168.1.1", "kubectl/1.28", null, 150, Instant.now()
        );

        when(getAuditLogUseCase.getById(1L)).thenReturn(auditLog);
        when(mapper.toResponse(auditLog)).thenReturn(response);

        mockMvc.perform(get("/api/v1/audit-logs/1"))
                .andExpect(status().isOk());
    }

    @Test
    void getAuditLog_shouldReturn404_whenNotExists() throws Exception {
        when(getAuditLogUseCase.getById(99L))
                .thenThrow(new NotFoundException(LoggingErrorCode.AUDIT_LOG_NOT_FOUND));

        mockMvc.perform(get("/api/v1/audit-logs/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHistogram_shouldReturn200() throws Exception {
        var start = Instant.parse("2024-01-01T00:00:00Z");
        var end = Instant.parse("2024-01-02T00:00:00Z");
        var bucket = new HistogramBucket(start, 10);
        var bucketResponse = new HistogramBucketResponse(start, 10);

        when(getLogHistogramUseCase.getHistogram(start, end, "hour"))
                .thenReturn(List.of(bucket));
        when(mapper.toResponse(bucket)).thenReturn(bucketResponse);

        mockMvc.perform(get("/api/v1/audit-logs/histogram")
                        .param("startTime", "2024-01-01T00:00:00Z")
                        .param("endTime", "2024-01-02T00:00:00Z")
                        .param("interval", "hour"))
                .andExpect(status().isOk());
    }

    @Test
    void getHistogram_shouldUseDefaultInterval() throws Exception {
        var start = Instant.parse("2024-01-01T00:00:00Z");
        var end = Instant.parse("2024-01-02T00:00:00Z");

        when(getLogHistogramUseCase.getHistogram(start, end, "hour"))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/audit-logs/histogram")
                        .param("startTime", "2024-01-01T00:00:00Z")
                        .param("endTime", "2024-01-02T00:00:00Z"))
                .andExpect(status().isOk());
    }
}
