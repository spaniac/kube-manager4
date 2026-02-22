package com.kubemanager.monitor.support;

import com.kubemanager.monitor.domain.model.AlertRule;
import com.kubemanager.monitor.domain.model.AlertSeverity;
import com.kubemanager.monitor.domain.model.Dashboard;
import com.kubemanager.monitor.domain.model.DashboardPanel;
import com.kubemanager.monitor.domain.model.MetricPreset;
import com.kubemanager.monitor.domain.model.MetricQueryResult;
import com.kubemanager.monitor.domain.model.MetricSeries;
import com.kubemanager.monitor.domain.model.MetricValue;
import com.kubemanager.monitor.domain.model.PanelPosition;
import com.kubemanager.monitor.domain.model.PanelType;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TestFixtures {

    public static Dashboard aDashboard() {
        return new Dashboard(
                1L,
                "test-dashboard",
                "Test Dashboard",
                1L,
                false,
                List.of(aDashboardPanel()),
                1L,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static Dashboard aDashboard(Long id, String name) {
        return new Dashboard(
                id,
                name,
                "Description for " + name,
                1L,
                false,
                List.of(aDashboardPanel()),
                1L,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static Dashboard aDeletedDashboard() {
        return new Dashboard(
                1L,
                "deleted-dashboard",
                "Deleted Dashboard",
                1L,
                false,
                Collections.emptyList(),
                1L,
                Instant.now(),
                Instant.now(),
                Instant.now()
        );
    }

    public static DashboardPanel aDashboardPanel() {
        return new DashboardPanel(
                1L,
                "cpu-usage",
                "CPU Usage",
                PanelType.LINE_CHART,
                "rate(container_cpu_usage_seconds_total[5m])",
                new PanelPosition(0, 0, 6, 4),
                Map.of(),
                0
        );
    }

    public static AlertRule anAlertRule() {
        return new AlertRule(
                1L,
                "high-cpu-alert",
                "High CPU Alert",
                1L,
                "avg(rate(container_cpu_usage_seconds_total[5m])) > 0.8",
                AlertSeverity.WARNING,
                "5m",
                1L,
                Map.of("team", "infra"),
                Map.of("summary", "High CPU usage detected"),
                true,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static AlertRule anAlertRule(Long id, String name) {
        return new AlertRule(
                id,
                name,
                "Description for " + name,
                1L,
                "avg(rate(container_cpu_usage_seconds_total[5m])) > 0.8",
                AlertSeverity.WARNING,
                "5m",
                1L,
                Map.of("team", "infra"),
                Map.of("summary", "Alert: " + name),
                true,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static MetricPreset aMetricPreset() {
        return new MetricPreset(
                1L,
                "cpu_usage",
                "compute",
                "CPU Usage",
                "rate(container_cpu_usage_seconds_total[5m])",
                "%",
                "CPU usage percentage",
                0
        );
    }

    public static MetricPreset aMetricPreset(Long id, String name, String category) {
        return new MetricPreset(
                id,
                name,
                category,
                name + " Display",
                "promql_query_for_" + name,
                "%",
                "Description for " + name,
                0
        );
    }

    public static MetricQueryResult aMetricQueryResult() {
        return new MetricQueryResult(
                "vector",
                List.of(aMetricSeries())
        );
    }

    public static MetricQueryResult anEmptyMetricQueryResult() {
        return new MetricQueryResult("vector", Collections.emptyList());
    }

    public static MetricSeries aMetricSeries() {
        return new MetricSeries(
                Map.of("__name__", "cpu_usage", "instance", "node1"),
                List.of(new MetricValue(1700000000.0, "0.75"))
        );
    }
}
