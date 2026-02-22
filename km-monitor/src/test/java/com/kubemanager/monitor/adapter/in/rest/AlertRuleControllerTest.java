package com.kubemanager.monitor.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.AlertRuleResponse;
import com.kubemanager.monitor.adapter.in.rest.dto.CreateAlertRuleRequest;
import com.kubemanager.monitor.adapter.in.rest.dto.UpdateAlertRuleRequest;
import com.kubemanager.monitor.adapter.in.rest.mapper.MonitorRestMapper;
import com.kubemanager.monitor.application.port.in.ManageAlertRuleUseCase;
import com.kubemanager.monitor.domain.model.AlertRule;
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
@DisplayName("AlertRuleController 단위 테스트")
class AlertRuleControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManageAlertRuleUseCase manageAlertRuleUseCase;
    @Mock private MonitorRestMapper mapper;

    @InjectMocks
    private AlertRuleController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private AlertRuleResponse sampleResponse() {
        return new AlertRuleResponse(
                1L, "high-cpu-alert", "High CPU Alert", 1L,
                "avg(rate(cpu[5m])) > 0.8", "WARNING", "5m", 1L,
                Map.of("team", "infra"), Map.of("summary", "CPU high"),
                true, 1L, Instant.now(), Instant.now()
        );
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/alert-rules - 알림 규칙 목록을 200으로 반환한다")
    void listAlertRules_shouldReturn200() throws Exception {
        var rules = List.of(TestFixtures.anAlertRule());
        var pageResult = new PageResponse<>(rules, 0, 20, 1L, 1, false, false);
        when(manageAlertRuleUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(AlertRule.class))).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/monitoring/alert-rules")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/alert-rules - 알림 규칙 생성 시 201을 반환한다")
    void createAlertRule_shouldReturn201() throws Exception {
        var request = new CreateAlertRuleRequest(
                "high-cpu", "High CPU", 1L,
                "avg(rate(cpu[5m])) > 0.8", "WARNING", "5m", 1L,
                Map.of("team", "infra"), Map.of("summary", "CPU high"), 1L);
        var alertRule = TestFixtures.anAlertRule(1L, "high-cpu");

        when(manageAlertRuleUseCase.create(any())).thenReturn(alertRule);
        when(mapper.toResponse(any(AlertRule.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/monitoring/alert-rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/monitoring/alert-rules/{id} - 단일 알림 규칙을 200으로 반환한다")
    void getAlertRule_shouldReturn200() throws Exception {
        var alertRule = TestFixtures.anAlertRule(1L, "rule");
        when(manageAlertRuleUseCase.getById(1L)).thenReturn(alertRule);
        when(mapper.toResponse(any(AlertRule.class))).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/monitoring/alert-rules/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("PUT /api/v1/monitoring/alert-rules/{id} - 알림 규칙 업데이트 시 200을 반환한다")
    void updateAlertRule_shouldReturn200() throws Exception {
        var request = new UpdateAlertRuleRequest(
                "updated-rule", "Updated Desc", "new_expr > 0.9",
                "CRITICAL", "10m", 2L, Map.of(), Map.of(), false);
        var alertRule = TestFixtures.anAlertRule(1L, "updated-rule");

        when(manageAlertRuleUseCase.update(any())).thenReturn(alertRule);
        when(mapper.toResponse(any(AlertRule.class))).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/monitoring/alert-rules/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/monitoring/alert-rules/{id} - 알림 규칙 삭제 시 204를 반환한다")
    void deleteAlertRule_shouldReturn204() throws Exception {
        doNothing().when(manageAlertRuleUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/monitoring/alert-rules/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/monitoring/alert-rules - name이 blank이면 400을 반환한다")
    void createAlertRule_shouldReturn400_whenNameBlank() throws Exception {
        var request = new CreateAlertRuleRequest(
                "", "desc", 1L, "expr", "WARNING", "5m", null,
                Map.of(), Map.of(), 1L);

        mockMvc.perform(post("/api/v1/monitoring/alert-rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
