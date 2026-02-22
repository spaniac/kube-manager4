package com.kubemanager.monitor.adapter.in.rest.mapper;

import com.kubemanager.monitor.adapter.in.rest.dto.ActiveAlertResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.AlertRuleResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.ClusterOverviewResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardPanelResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.MetricPresetResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.MetricQueryResultResponse;
import com.kubemanager.monitor.application.port.in.GetActiveAlertsUseCase;
import com.kubemanager.monitor.application.port.in.GetClusterMetricsUseCase;
import com.kubemanager.monitor.domain.model.AlertRule;
import com.kubemanager.monitor.domain.model.Dashboard;
import com.kubemanager.monitor.domain.model.DashboardPanel;
import com.kubemanager.monitor.domain.model.MetricPreset;
import com.kubemanager.monitor.domain.model.MetricQueryResult;
import com.kubemanager.monitor.domain.model.MetricSeries;

import org.mapstruct.Mapper;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface MonitorRestMapper {

    default MetricQueryResultResponse toResponse(MetricQueryResult result) {
        if (result == null) return null;
        List<MetricQueryResultResponse.SeriesResponse> series = result.result() != null
                ? result.result().stream().map(this::toSeriesResponse).toList()
                : Collections.emptyList();
        return new MetricQueryResultResponse(result.resultType(), series);
    }

    default MetricQueryResultResponse.SeriesResponse toSeriesResponse(MetricSeries series) {
        if (series == null) return null;
        List<List<Object>> values = series.values() != null
                ? series.values().stream()
                    .map(v -> List.<Object>of(v.timestamp(), v.value()))
                    .toList()
                : Collections.emptyList();
        return new MetricQueryResultResponse.SeriesResponse(series.metric(), values);
    }

    default ClusterOverviewResponse toResponse(GetClusterMetricsUseCase.ClusterOverview overview) {
        if (overview == null) return null;
        return new ClusterOverviewResponse(
                overview.clusterId(),
                new ClusterOverviewResponse.MetricsResponse(
                        overview.cpuUsagePercent(),
                        overview.memoryUsagePercent(),
                        overview.podCount(),
                        overview.nodeCount(),
                        overview.podStatusDistribution()
                ),
                overview.timestamp()
        );
    }

    default DashboardResponse toResponse(Dashboard dashboard) {
        if (dashboard == null) return null;
        List<DashboardPanelResponse> panels = dashboard.panels() != null
                ? dashboard.panels().stream().map(this::toPanelResponse).toList()
                : Collections.emptyList();
        return new DashboardResponse(
                dashboard.id(),
                dashboard.name(),
                dashboard.description(),
                dashboard.clusterId(),
                dashboard.isDefault(),
                panels,
                dashboard.createdBy(),
                dashboard.createdAt(),
                dashboard.updatedAt()
        );
    }

    default DashboardPanelResponse toPanelResponse(DashboardPanel panel) {
        if (panel == null) return null;
        return new DashboardPanelResponse(
                panel.id(),
                panel.panelKey(),
                panel.title(),
                panel.panelType() != null ? panel.panelType().name() : null,
                panel.promqlQuery(),
                panel.position() != null ? panel.position().x() : 0,
                panel.position() != null ? panel.position().y() : 0,
                panel.position() != null ? panel.position().width() : 6,
                panel.position() != null ? panel.position().height() : 4,
                panel.options(),
                panel.sortOrder()
        );
    }

    default AlertRuleResponse toResponse(AlertRule alertRule) {
        if (alertRule == null) return null;
        return new AlertRuleResponse(
                alertRule.id(),
                alertRule.name(),
                alertRule.description(),
                alertRule.clusterId(),
                alertRule.promqlExpr(),
                alertRule.severity() != null ? alertRule.severity().name() : null,
                alertRule.duration(),
                alertRule.channelId(),
                alertRule.labels(),
                alertRule.annotations(),
                alertRule.enabled(),
                alertRule.createdBy(),
                alertRule.createdAt(),
                alertRule.updatedAt()
        );
    }

    default ActiveAlertResponse toResponse(GetActiveAlertsUseCase.ActiveAlert alert) {
        if (alert == null) return null;
        return new ActiveAlertResponse(
                alert.name(),
                alert.state(),
                alert.severity(),
                alert.message(),
                alert.labels(),
                alert.activeAt()
        );
    }

    default MetricPresetResponse toResponse(MetricPreset preset) {
        if (preset == null) return null;
        return new MetricPresetResponse(
                preset.id(),
                preset.name(),
                preset.category(),
                preset.displayName(),
                preset.promqlQuery(),
                preset.unit(),
                preset.description()
        );
    }
}
