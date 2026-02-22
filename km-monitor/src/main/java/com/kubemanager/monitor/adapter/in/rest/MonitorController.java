package com.kubemanager.monitor.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.ActiveAlertResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.ClusterOverviewResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.MetricPresetResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.MetricQueryResultResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.QueryInstantRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.QueryRangeRequest;
import com.kubemanager.monitor.adapter.in.rest.mapper.MonitorRestMapper;
import com.kubemanager.monitor.application.port.in.GetActiveAlertsUseCase;
import com.kubemanager.monitor.application.port.in.GetClusterMetricsUseCase;
import com.kubemanager.monitor.application.port.in.GetMetricPresetsUseCase;
import com.kubemanager.monitor.application.port.in.QueryMetricsUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/monitoring")
@RequiredArgsConstructor
public class MonitorController {

    private final QueryMetricsUseCase queryMetricsUseCase;
    private final GetClusterMetricsUseCase getClusterMetricsUseCase;
    private final GetActiveAlertsUseCase getActiveAlertsUseCase;
    private final GetMetricPresetsUseCase getMetricPresetsUseCase;
    private final MonitorRestMapper mapper;

    @PostMapping("/query")
    public ResponseEntity<ApiResponse<MetricQueryResultResponse>> queryInstant(
            @Valid @RequestBody QueryInstantRequest request) {

        var command = new QueryMetricsUseCase.QueryInstantCommand(request.clusterId(), request.query());
        var result = queryMetricsUseCase.queryInstant(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(result)));
    }

    @PostMapping("/query-range")
    public ResponseEntity<ApiResponse<MetricQueryResultResponse>> queryRange(
            @Valid @RequestBody QueryRangeRequest request) {

        var command = new QueryMetricsUseCase.QueryRangeCommand(
                request.clusterId(), request.query(), request.start(), request.end(), request.step());
        var result = queryMetricsUseCase.queryRange(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(result)));
    }

    @GetMapping("/clusters/{clusterId}/overview")
    public ResponseEntity<ApiResponse<ClusterOverviewResponse>> getClusterOverview(
            @PathVariable Long clusterId) {

        var overview = getClusterMetricsUseCase.getClusterOverview(clusterId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(overview)));
    }

    @GetMapping("/presets")
    public ResponseEntity<ApiResponse<List<MetricPresetResponse>>> getPresets(
            @RequestParam(required = false) String category) {

        var presets = (category != null && !category.isBlank())
                ? getMetricPresetsUseCase.getPresets(category)
                : getMetricPresetsUseCase.getAllPresets();
        var response = presets.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<ActiveAlertResponse>>> getActiveAlerts(
            @RequestParam Long clusterId) {

        var alerts = getActiveAlertsUseCase.getActiveAlerts(clusterId);
        var response = alerts.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }
}
