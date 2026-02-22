package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.GetActiveAlertsUseCase;
import com.kubemanager.monitor.application.port.in.GetClusterMetricsUseCase;
import com.kubemanager.monitor.application.port.in.GetMetricPresetsUseCase;
import com.kubemanager.monitor.application.port.in.QueryMetricsUseCase;
import com.kubemanager.monitor.application.port.out.ClusterServicePort;
import com.kubemanager.monitor.application.port.out.MetricPresetPersistencePort;
import com.kubemanager.monitor.application.port.out.PrometheusQueryPort;
import com.kubemanager.monitor.domain.exception.MonitorErrorCode;
import com.kubemanager.monitor.domain.model.MetricPreset;
import com.kubemanager.monitor.domain.model.MetricQueryResult;
import com.kubemanager.monitor.domain.model.MetricSeries;
import com.kubemanager.monitor.domain.model.MetricValue;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class MetricQueryService implements QueryMetricsUseCase, GetClusterMetricsUseCase,
        GetActiveAlertsUseCase, GetMetricPresetsUseCase {

    private final PrometheusQueryPort prometheusQueryPort;
    private final ClusterServicePort clusterServicePort;
    private final MetricPresetPersistencePort metricPresetPersistencePort;

    @Override
    public MetricQueryResult queryRange(QueryRangeCommand command) {
        validateCluster(command.clusterId());
        return prometheusQueryPort.queryRange(command.query(), command.start(), command.end(), command.step());
    }

    @Override
    public MetricQueryResult queryInstant(QueryInstantCommand command) {
        validateCluster(command.clusterId());
        return prometheusQueryPort.queryInstant(command.query());
    }

    @Override
    public ClusterOverview getClusterOverview(Long clusterId) {
        validateCluster(clusterId);

        double cpuUsage = extractScalarValue(prometheusQueryPort.queryInstant(
                "sum(rate(container_cpu_usage_seconds_total{container!=\"\"}[5m])) / sum(machine_cpu_cores) * 100"));
        double memoryUsage = extractScalarValue(prometheusQueryPort.queryInstant(
                "sum(container_memory_working_set_bytes{container!=\"\"}) / sum(machine_memory_bytes) * 100"));
        long podCount = (long) extractScalarValue(prometheusQueryPort.queryInstant(
                "count(kube_pod_info)"));
        long nodeCount = (long) extractScalarValue(prometheusQueryPort.queryInstant(
                "count(kube_node_info)"));

        Map<String, Long> podStatus = extractLabeledValues(prometheusQueryPort.queryInstant(
                "sum by (phase) (kube_pod_status_phase)"), "phase");

        return new ClusterOverview(
                clusterId,
                cpuUsage,
                memoryUsage,
                podCount,
                nodeCount,
                podStatus,
                Instant.now()
        );
    }

    @Override
    public List<ActiveAlert> getActiveAlerts(Long clusterId) {
        validateCluster(clusterId);
        List<Map<String, Object>> alerts = prometheusQueryPort.getAlerts();
        return alerts.stream()
                .map(this::toActiveAlert)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetricPreset> getPresets(String category) {
        return metricPresetPersistencePort.findByCategory(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MetricPreset> getAllPresets() {
        return metricPresetPersistencePort.findAll();
    }

    private void validateCluster(Long clusterId) {
        if (!clusterServicePort.clusterExists(clusterId)) {
            throw new NotFoundException(MonitorErrorCode.CLUSTER_NOT_FOUND);
        }
    }

    private double extractScalarValue(MetricQueryResult result) {
        if (result == null || result.result() == null || result.result().isEmpty()) {
            return 0.0;
        }
        MetricSeries series = result.result().getFirst();
        if (series.values() == null || series.values().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(series.values().getFirst().value());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private Map<String, Long> extractLabeledValues(MetricQueryResult result, String labelKey) {
        if (result == null || result.result() == null) {
            return Collections.emptyMap();
        }
        Map<String, Long> map = new LinkedHashMap<>();
        for (MetricSeries series : result.result()) {
            String label = series.metric() != null ? series.metric().getOrDefault(labelKey, "unknown") : "unknown";
            if (series.values() != null && !series.values().isEmpty()) {
                try {
                    map.put(label, (long) Double.parseDouble(series.values().getFirst().value()));
                } catch (NumberFormatException e) {
                    map.put(label, 0L);
                }
            }
        }
        return map;
    }

    @SuppressWarnings("unchecked")
    private ActiveAlert toActiveAlert(Map<String, Object> alert) {
        Map<String, String> labels = alert.containsKey("labels")
                ? (Map<String, String>) alert.get("labels")
                : Collections.emptyMap();
        return new ActiveAlert(
                String.valueOf(alert.getOrDefault("name", "")),
                String.valueOf(alert.getOrDefault("state", "")),
                labels.getOrDefault("severity", ""),
                String.valueOf(alert.getOrDefault("message", "")),
                labels,
                String.valueOf(alert.getOrDefault("activeAt", ""))
        );
    }
}
