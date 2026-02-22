package com.kubemanager.logging.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.logging.adapter.in.rest.dto.AuditLogResponse;
import com.kubemanager.logging.adapter.in.rest.dto.HistogramBucketResponse;
import com.kubemanager.logging.adapter.in.rest.mapper.LoggingRestMapper;
import com.kubemanager.logging.application.port.in.GetAuditLogUseCase;
import com.kubemanager.logging.application.port.in.GetLogHistogramUseCase;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase;
import com.kubemanager.logging.application.port.in.SearchAuditLogsUseCase.AuditLogSearchQuery;
import com.kubemanager.logging.domain.model.AuditAction;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final SearchAuditLogsUseCase searchAuditLogsUseCase;
    private final GetAuditLogUseCase getAuditLogUseCase;
    private final GetLogHistogramUseCase getLogHistogramUseCase;
    private final LoggingRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> searchAuditLogs(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Long clusterId,
            @RequestParam(required = false) AuditAction action,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) Instant startTime,
            @RequestParam(required = false) Instant endTime) {

        var query = new AuditLogSearchQuery(userId, username, clusterId, action, resourceType, startTime, endTime);
        var result = searchAuditLogsUseCase.search(query, pageRequest.toSpringPageable());
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.ofPage(mapped));
    }

    @GetMapping("/{logId}")
    public ResponseEntity<ApiResponse<AuditLogResponse>> getAuditLog(@PathVariable Long logId) {
        var auditLog = getAuditLogUseCase.getById(logId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(auditLog)));
    }

    @GetMapping("/histogram")
    public ResponseEntity<ApiResponse<List<HistogramBucketResponse>>> getHistogram(
            @RequestParam Instant startTime,
            @RequestParam Instant endTime,
            @RequestParam(defaultValue = "hour") String interval) {

        var buckets = getLogHistogramUseCase.getHistogram(startTime, endTime, interval);
        var response = buckets.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}
