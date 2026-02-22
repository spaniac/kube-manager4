package com.kubemanager.monitor.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.CreateDashboardRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardPanelRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardPanelResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.DashboardResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.UpdateDashboardRequest;
import com.kubemanager.monitor.adapter.in.rest.mapper.MonitorRestMapper;
import com.kubemanager.monitor.application.port.in.ManageDashboardUseCase;
import com.kubemanager.monitor.domain.model.Dashboard;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardController 단위 테스트")
class DashboardControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManageDashboardUseCase manageDashboardUseCase;
    @Mock private MonitorRestMapper mapper;

    @InjectMocks
    private DashboardController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private DashboardResponse sampleResponse() {
        return new DashboardResponse(
                1L, "test-dashboard", "Test Dashboard", 1L, false,
                List.of(new DashboardPanelResponse(1L, "cpu-usage", "CPU Usage", "LINE_CHART",
                        "query", 0, 0, 6, 4, Map.of(), 0)),
                1L, Instant.now(), Instant.now()
        );
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/dashboards - 대시보드 목록을 200으로 반환한다")
    void listDashboards_shouldReturn200() throws Exception {
        var dashboards = List.of(TestFixtures.aDashboard());
        var pageResult = new PageResponse<>(dashboards, 0, 20, 1L, 1, false, false);
        when(manageDashboardUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(Dashboard.class))).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/monitoring/dashboards")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/dashboards - 대시보드 생성 시 201을 반환한다")
    void createDashboard_shouldReturn201() throws Exception {
        var panels = List.of(new DashboardPanelRequest(
                "cpu", "CPU Usage", "LINE_CHART", "query", 0, 0, 6, 4, null, 0));
        var request = new CreateDashboardRequest("new-dash", "New Dashboard", 1L, false, panels, 1L);
        var dashboard = TestFixtures.aDashboard(1L, "new-dash");

        when(manageDashboardUseCase.create(any())).thenReturn(dashboard);
        when(mapper.toResponse(any(Dashboard.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/monitoring/dashboards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/dashboards/{id} - 단일 대시보드를 200으로 반환한다")
    void getDashboard_shouldReturn200() throws Exception {
        var dashboard = TestFixtures.aDashboard(1L, "dash");
        when(manageDashboardUseCase.getById(1L)).thenReturn(dashboard);
        when(mapper.toResponse(any(Dashboard.class))).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/monitoring/dashboards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("PUT /api/v1/monitoring/dashboards/{id} - 대시보드 업데이트 시 200을 반환한다")
    void updateDashboard_shouldReturn200() throws Exception {
        var request = new UpdateDashboardRequest("updated-dash", "Updated Desc", true, null);
        var dashboard = TestFixtures.aDashboard(1L, "updated-dash");

        when(manageDashboardUseCase.update(any())).thenReturn(dashboard);
        when(mapper.toResponse(any(Dashboard.class))).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/monitoring/dashboards/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/monitoring/dashboards/{id} - 대시보드 삭제 시 204를 반환한다")
    void deleteDashboard_shouldReturn204() throws Exception {
        doNothing().when(manageDashboardUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/monitoring/dashboards/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/dashboards - name이 blank이면 400을 반환한다")
    void createDashboard_shouldReturn400_whenNameBlank() throws Exception {
        var request = new CreateDashboardRequest("", "Desc", 1L, false, null, 1L);

        mockMvc.perform(post("/api/v1/monitoring/dashboards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
