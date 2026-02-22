package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.GetActiveAlertsUseCase;
import com.kubemanager.monitor.application.port.in.GetClusterMetricsUseCase;
import com.kubemanager.monitor.application.port.in.QueryMetricsUseCase;
import com.kubemanager.monitor.application.port.out.ClusterServicePort;
import com.kubemanager.monitor.application.port.out.MetricPresetPersistencePort;
import com.kubemanager.monitor.application.port.out.PrometheusQueryPort;
import com.kubemanager.monitor.domain.model.MetricQueryResult;
import com.kubemanager.monitor.domain.model.MetricSeries;
import com.kubemanager.monitor.domain.model.MetricValue;
import com.kubemanager.monitor.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MetricQueryServiceTest {

    @Mock
    private PrometheusQueryPort prometheusQueryPort;

    @Mock
    private ClusterServicePort clusterServicePort;

    @Mock
    private MetricPresetPersistencePort metricPresetPersistencePort;

    @InjectMocks
    private MetricQueryService metricQueryService;

    @Test
    void queryRange_shouldReturnResult_whenClusterExists() {
        var command = new QueryMetricsUseCase.QueryRangeCommand(
                1L, "up", Instant.now().minusSeconds(3600), Instant.now(), "15s");
        var expected = TestFixtures.aMetricQueryResult();

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(prometheusQueryPort.queryRange(anyString(), any(), any(), anyString())).thenReturn(expected);

        var result = metricQueryService.queryRange(command);

        assertThat(result).isEqualTo(expected);
        assertThat(result.resultType()).isEqualTo("vector");
    }

    @Test
    void queryRange_shouldThrowNotFound_whenClusterNotExists() {
        var command = new QueryMetricsUseCase.QueryRangeCommand(
                99L, "up", Instant.now().minusSeconds(3600), Instant.now(), "15s");

        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> metricQueryService.queryRange(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void queryInstant_shouldReturnResult_whenClusterExists() {
        var command = new QueryMetricsUseCase.QueryInstantCommand(1L, "up");
        var expected = TestFixtures.aMetricQueryResult();

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(prometheusQueryPort.queryInstant("up")).thenReturn(expected);

        var result = metricQueryService.queryInstant(command);

        assertThat(result).isEqualTo(expected);
    }

    @Test
    void queryInstant_shouldThrowNotFound_whenClusterNotExists() {
        var command = new QueryMetricsUseCase.QueryInstantCommand(99L, "up");

        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> metricQueryService.queryInstant(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getClusterOverview_shouldReturnOverview_whenClusterExists() {
        when(clusterServicePort.clusterExists(1L)).thenReturn(true);

        var cpuResult = new MetricQueryResult("vector", List.of(
                new MetricSeries(Map.of(), List.of(new MetricValue(1700000000.0, "45.5")))));
        var memResult = new MetricQueryResult("vector", List.of(
                new MetricSeries(Map.of(), List.of(new MetricValue(1700000000.0, "60.2")))));
        var podCountResult = new MetricQueryResult("vector", List.of(
                new MetricSeries(Map.of(), List.of(new MetricValue(1700000000.0, "50")))));
        var nodeCountResult = new MetricQueryResult("vector", List.of(
                new MetricSeries(Map.of(), List.of(new MetricValue(1700000000.0, "3")))));
        var podStatusResult = new MetricQueryResult("vector", List.of(
                new MetricSeries(Map.of("phase", "Running"), List.of(new MetricValue(1700000000.0, "45"))),
                new MetricSeries(Map.of("phase", "Pending"), List.of(new MetricValue(1700000000.0, "5")))));

        when(prometheusQueryPort.queryInstant(anyString()))
                .thenReturn(cpuResult, memResult, podCountResult, nodeCountResult, podStatusResult);

        var overview = metricQueryService.getClusterOverview(1L);

        assertThat(overview.clusterId()).isEqualTo(1L);
        assertThat(overview.cpuUsagePercent()).isEqualTo(45.5);
        assertThat(overview.memoryUsagePercent()).isEqualTo(60.2);
        assertThat(overview.podCount()).isEqualTo(50L);
        assertThat(overview.nodeCount()).isEqualTo(3L);
        assertThat(overview.podStatusDistribution()).containsEntry("Running", 45L);
        assertThat(overview.podStatusDistribution()).containsEntry("Pending", 5L);
    }

    @Test
    void getClusterOverview_shouldThrowNotFound_whenClusterNotExists() {
        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> metricQueryService.getClusterOverview(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getClusterOverview_shouldReturnZeros_whenPrometheusReturnsEmpty() {
        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(prometheusQueryPort.queryInstant(anyString())).thenReturn(TestFixtures.anEmptyMetricQueryResult());

        var overview = metricQueryService.getClusterOverview(1L);

        assertThat(overview.cpuUsagePercent()).isEqualTo(0.0);
        assertThat(overview.memoryUsagePercent()).isEqualTo(0.0);
        assertThat(overview.podCount()).isEqualTo(0L);
        assertThat(overview.nodeCount()).isEqualTo(0L);
    }

    @Test
    void getActiveAlerts_shouldReturnAlerts_whenClusterExists() {
        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        var alertData = List.<Map<String, Object>>of(
                Map.of("name", "HighCPU", "state", "firing", "message", "CPU high",
                        "labels", Map.of("severity", "critical"), "activeAt", "2024-01-01T00:00:00Z"));
        when(prometheusQueryPort.getAlerts()).thenReturn(alertData);

        var result = metricQueryService.getActiveAlerts(1L);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().name()).isEqualTo("HighCPU");
        assertThat(result.getFirst().state()).isEqualTo("firing");
        assertThat(result.getFirst().severity()).isEqualTo("critical");
    }

    @Test
    void getActiveAlerts_shouldThrowNotFound_whenClusterNotExists() {
        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> metricQueryService.getActiveAlerts(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getPresets_shouldReturnPresetsByCategory() {
        var presets = List.of(TestFixtures.aMetricPreset());
        when(metricPresetPersistencePort.findByCategory("compute")).thenReturn(presets);

        var result = metricQueryService.getPresets("compute");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().category()).isEqualTo("compute");
    }

    @Test
    void getAllPresets_shouldReturnAllPresets() {
        var presets = List.of(
                TestFixtures.aMetricPreset(1L, "cpu", "compute"),
                TestFixtures.aMetricPreset(2L, "memory", "compute"),
                TestFixtures.aMetricPreset(3L, "disk", "storage"));
        when(metricPresetPersistencePort.findAll()).thenReturn(presets);

        var result = metricQueryService.getAllPresets();

        assertThat(result).hasSize(3);
    }
}
