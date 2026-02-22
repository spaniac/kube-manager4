package com.kubemanager.monitor.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import com.kubemanager.monitor.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("MonitorController 단위 테스트")
class MonitorControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private QueryMetricsUseCase queryMetricsUseCase;
    @Mock private GetClusterMetricsUseCase getClusterMetricsUseCase;
    @Mock private GetActiveAlertsUseCase getActiveAlertsUseCase;
    @Mock private GetMetricPresetsUseCase getMetricPresetsUseCase;
    @Mock private MonitorRestMapper mapper;

    @InjectMocks
    private MonitorController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/query - 즉시 쿼리 시 200을 반환한다")
    void queryInstant_shouldReturn200() throws Exception {
        var request = new QueryInstantRequest(1L, "up");
        var queryResult = TestFixtures.aMetricQueryResult();
        var response = new MetricQueryResultResponse("vector", Collections.emptyList());

        when(queryMetricsUseCase.queryInstant(any())).thenReturn(queryResult);
        when(mapper.toResponse(queryResult)).thenReturn(response);

        mockMvc.perform(post("/api/v1/monitoring/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/query-range - 범위 쿼리 시 200을 반환한다")
    void queryRange_shouldReturn200() throws Exception {
        var request = new QueryRangeRequest(
                1L, "up", Instant.now().minusSeconds(3600), Instant.now(), "15s");
        var queryResult = TestFixtures.aMetricQueryResult();
        var response = new MetricQueryResultResponse("matrix", Collections.emptyList());

        when(queryMetricsUseCase.queryRange(any())).thenReturn(queryResult);
        when(mapper.toResponse(queryResult)).thenReturn(response);

        mockMvc.perform(post("/api/v1/monitoring/query-range")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/clusters/{clusterId}/overview - 클러스터 개요를 200으로 반환한다")
    void getClusterOverview_shouldReturn200() throws Exception {
        var overview = new GetClusterMetricsUseCase.ClusterOverview(
                1L, 45.5, 60.2, 50, 3, Map.of("Running", 45L), Instant.now());
        var response = new ClusterOverviewResponse(
                1L,
                new ClusterOverviewResponse.MetricsResponse(45.5, 60.2, 50, 3, Map.of("Running", 45L)),
                Instant.now());

        when(getClusterMetricsUseCase.getClusterOverview(1L)).thenReturn(overview);
        when(mapper.toResponse(overview)).thenReturn(response);

        mockMvc.perform(get("/api/v1/monitoring/clusters/1/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/presets - 프리셋 목록을 200으로 반환한다")
    void getPresets_shouldReturn200_withoutCategory() throws Exception {
        var presets = List.of(TestFixtures.aMetricPreset());
        var presetResponse = new MetricPresetResponse(1L, "cpu_usage", "compute", "CPU Usage", "query", "%", "desc");

        when(getMetricPresetsUseCase.getAllPresets()).thenReturn(presets);
        when(mapper.toResponse(any(com.kubemanager.monitor.domain.model.MetricPreset.class)))
                .thenReturn(presetResponse);

        mockMvc.perform(get("/api/v1/monitoring/presets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/presets?category=compute - 카테고리별 프리셋을 200으로 반환한다")
    void getPresets_shouldReturn200_withCategory() throws Exception {
        var presets = List.of(TestFixtures.aMetricPreset());
        var presetResponse = new MetricPresetResponse(1L, "cpu_usage", "compute", "CPU Usage", "query", "%", "desc");

        when(getMetricPresetsUseCase.getPresets("compute")).thenReturn(presets);
        when(mapper.toResponse(any(com.kubemanager.monitor.domain.model.MetricPreset.class)))
                .thenReturn(presetResponse);

        mockMvc.perform(get("/api/v1/monitoring/presets").param("category", "compute"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/alerts - 활성 알림을 200으로 반환한다")
    void getActiveAlerts_shouldReturn200() throws Exception {
        var alerts = List.of(
                new GetActiveAlertsUseCase.ActiveAlert("HighCPU", "firing", "critical", "CPU high",
                        Map.of("severity", "critical"), "2024-01-01T00:00:00Z"));
        var alertResponse = new ActiveAlertResponse("HighCPU", "firing", "critical", "CPU high",
                Map.of("severity", "critical"), "2024-01-01T00:00:00Z");

        when(getActiveAlertsUseCase.getActiveAlerts(1L)).thenReturn(alerts);
        when(mapper.toResponse(any(GetActiveAlertsUseCase.ActiveAlert.class))).thenReturn(alertResponse);

        mockMvc.perform(get("/api/v1/monitoring/alerts").param("clusterId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
