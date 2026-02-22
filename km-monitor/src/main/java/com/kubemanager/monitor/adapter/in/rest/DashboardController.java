package com.kubemanager.monitor.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.CreateDashboardRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardPanelRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.UpdateDashboardRequest;
import com.kubemanager.monitor.adapter.in.rest.mapper.MonitorRestMapper;
import com.kubemanager.monitor.application.port.in.ManageDashboardUseCase;
import com.kubemanager.monitor.domain.model.DashboardPanel;
import com.kubemanager.monitor.domain.model.PanelPosition;
import com.kubemanager.monitor.domain.model.PanelType;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/monitoring/dashboards")
@RequiredArgsConstructor
public class DashboardController {

    private final ManageDashboardUseCase manageDashboardUseCase;
    private final MonitorRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<DashboardResponse>>> listDashboards(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long clusterId) {

        var result = manageDashboardUseCase.list(pageRequest, clusterId);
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

    @PostMapping
    public ResponseEntity<ApiResponse<DashboardResponse>> createDashboard(
            @Valid @RequestBody CreateDashboardRequest request) {

        var command = new ManageDashboardUseCase.CreateDashboardCommand(
                request.name(),
                request.description(),
                request.clusterId(),
                request.isDefault(),
                toPanelDomainList(request.panels()),
                request.createdBy()
        );
        var dashboard = manageDashboardUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(dashboard)));
    }

    @GetMapping("/{dashboardId}")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard(
            @PathVariable Long dashboardId) {

        var dashboard = manageDashboardUseCase.getById(dashboardId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(dashboard)));
    }

    @PutMapping("/{dashboardId}")
    public ResponseEntity<ApiResponse<DashboardResponse>> updateDashboard(
            @PathVariable Long dashboardId,
            @Valid @RequestBody UpdateDashboardRequest request) {

        var command = new ManageDashboardUseCase.UpdateDashboardCommand(
                dashboardId,
                request.name(),
                request.description(),
                request.isDefault(),
                toPanelDomainList(request.panels())
        );
        var dashboard = manageDashboardUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(dashboard)));
    }

    @DeleteMapping("/{dashboardId}")
    public ResponseEntity<Void> deleteDashboard(@PathVariable Long dashboardId) {
        manageDashboardUseCase.delete(dashboardId);
        return ResponseEntity.noContent().build();
    }

    private List<DashboardPanel> toPanelDomainList(List<DashboardPanelRequest> panels) {
        if (panels == null) return Collections.emptyList();
        return panels.stream().map(this::toPanelDomain).toList();
    }

    private DashboardPanel toPanelDomain(DashboardPanelRequest request) {
        return new DashboardPanel(
                null,
                request.panelKey(),
                request.title(),
                PanelType.valueOf(request.panelType()),
                request.promqlQuery(),
                new PanelPosition(request.positionX(), request.positionY(), request.width(), request.height()),
                request.options() != null ? request.options() : Map.of(),
                request.sortOrder()
        );
    }
}
