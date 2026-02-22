package com.kubemanager.monitor.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.AlertRuleResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.CreateAlertRuleRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.UpdateAlertRuleRequest;
import com.kubemanager.monitor.adapter.in.rest.mapper.MonitorRestMapper;
import com.kubemanager.monitor.application.port.in.ManageAlertRuleUseCase;
import com.kubemanager.monitor.domain.model.AlertSeverity;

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

@RestController
@RequestMapping("/api/v1/monitoring/alert-rules")
@RequiredArgsConstructor
public class AlertRuleController {

    private final ManageAlertRuleUseCase manageAlertRuleUseCase;
    private final MonitorRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AlertRuleResponse>>> listAlertRules(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) Long clusterId) {

        var result = manageAlertRuleUseCase.list(pageRequest, clusterId);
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
    public ResponseEntity<ApiResponse<AlertRuleResponse>> createAlertRule(
            @Valid @RequestBody CreateAlertRuleRequest request) {

        var command = new ManageAlertRuleUseCase.CreateAlertRuleCommand(
                request.name(),
                request.description(),
                request.clusterId(),
                request.promqlExpr(),
                AlertSeverity.valueOf(request.severity()),
                request.duration(),
                request.channelId(),
                request.labels(),
                request.annotations(),
                request.createdBy()
        );
        var alertRule = manageAlertRuleUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.of(mapper.toResponse(alertRule)));
    }

    @GetMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<AlertRuleResponse>> getAlertRule(
            @PathVariable Long ruleId) {

        var alertRule = manageAlertRuleUseCase.getById(ruleId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(alertRule)));
    }

    @PutMapping("/{ruleId}")
    public ResponseEntity<ApiResponse<AlertRuleResponse>> updateAlertRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody UpdateAlertRuleRequest request) {

        var command = new ManageAlertRuleUseCase.UpdateAlertRuleCommand(
                ruleId,
                request.name(),
                request.description(),
                request.promqlExpr(),
                request.severity() != null ? AlertSeverity.valueOf(request.severity()) : null,
                request.duration(),
                request.channelId(),
                request.labels(),
                request.annotations(),
                request.enabled()
        );
        var alertRule = manageAlertRuleUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(alertRule)));
    }

    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Void> deleteAlertRule(@PathVariable Long ruleId) {
        manageAlertRuleUseCase.delete(ruleId);
        return ResponseEntity.noContent().build();
    }
}
