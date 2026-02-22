package com.kubemanager.devops.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.CreatePipelineRequest;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineResponse;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineRunResponse;
import com.kubemanager.devops.adapter.in.rest.dto.RunPipelineRequest;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.CancelPipelineRunUseCase;
import com.kubemanager.devops.application.port.in.GetPipelineRunsUseCase;
import com.kubemanager.devops.application.port.in.ManagePipelineUseCase;
import com.kubemanager.devops.application.port.in.RunPipelineUseCase;
import com.kubemanager.devops.application.port.in.StreamRunLogsUseCase;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineRun;
import com.kubemanager.devops.support.TestFixtures;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("PipelineController 단위 테스트")
class PipelineControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManagePipelineUseCase managePipelineUseCase;
    @Mock private RunPipelineUseCase runPipelineUseCase;
    @Mock private CancelPipelineRunUseCase cancelPipelineRunUseCase;
    @Mock private GetPipelineRunsUseCase getPipelineRunsUseCase;
    @Mock private StreamRunLogsUseCase streamRunLogsUseCase;
    @Mock private DevopsRestMapper mapper;

    @InjectMocks
    private PipelineController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private PipelineResponse samplePipelineResponse() {
        return new PipelineResponse(
                1L, "test-pipeline", "desc", 1L, 1L, "default",
                "TEKTON", 1L, "main", "pipeline.yaml", "MANUAL",
                null, null, true, 1L, Instant.now(), Instant.now()
        );
    }

    private PipelineRunResponse sampleRunResponse() {
        return new PipelineRunResponse(
                1L, 1L, "test-run-abc12345", "RUNNING", "MANUAL",
                Map.of(), Instant.now(), null, null, 1L
        );
    }

    @Test
    @DisplayName("POST /api/v1/devops/pipelines - 파이프라인 생성 시 201을 반환한다")
    void create_shouldReturn201() throws Exception {
        var request = new CreatePipelineRequest(
                "new-pipeline", "desc", 1L, 1L, "default",
                "TEKTON", 1L, "main", "pipeline.yaml", "MANUAL", 1L);
        var pipeline = TestFixtures.aPipeline(1L, "new-pipeline");

        when(managePipelineUseCase.create(any())).thenReturn(pipeline);
        when(mapper.toResponse(any(Pipeline.class))).thenReturn(samplePipelineResponse());

        mockMvc.perform(post("/api/v1/devops/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/pipelines - 파이프라인 목록을 200으로 반환한다")
    void list_shouldReturn200() throws Exception {
        var pipelines = List.of(TestFixtures.aPipeline());
        var pageResult = new PageResponse<>(pipelines, 0, 20, 1L, 1, false, false);
        when(managePipelineUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(Pipeline.class))).thenReturn(samplePipelineResponse());

        mockMvc.perform(get("/api/v1/devops/pipelines")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/pipelines/{id} - 단일 파이프라인을 200으로 반환한다")
    void getById_shouldReturn200() throws Exception {
        var pipeline = TestFixtures.aPipeline(1L, "pipeline");
        when(managePipelineUseCase.getById(1L)).thenReturn(pipeline);
        when(mapper.toResponse(any(Pipeline.class))).thenReturn(samplePipelineResponse());

        mockMvc.perform(get("/api/v1/devops/pipelines/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("PUT /api/v1/devops/pipelines/{id} - 파이프라인 업데이트 시 200을 반환한다")
    void update_shouldReturn200() throws Exception {
        var request = new CreatePipelineRequest(
                "updated", "desc", 1L, 1L, "default",
                "TEKTON", 1L, "main", "pipeline.yaml", "MANUAL", 1L);
        var pipeline = TestFixtures.aPipeline(1L, "updated");

        when(managePipelineUseCase.update(any())).thenReturn(pipeline);
        when(mapper.toResponse(any(Pipeline.class))).thenReturn(samplePipelineResponse());

        mockMvc.perform(put("/api/v1/devops/pipelines/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/devops/pipelines/{id} - 파이프라인 삭제 시 204를 반환한다")
    void delete_shouldReturn204() throws Exception {
        doNothing().when(managePipelineUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/devops/pipelines/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/devops/pipelines/{id}/runs - 파이프라인 실행 시 201을 반환한다")
    void run_shouldReturn201() throws Exception {
        var request = new RunPipelineRequest(Map.of("env", "dev"));
        var run = TestFixtures.aPipelineRun();

        when(runPipelineUseCase.run(any())).thenReturn(run);
        when(mapper.toResponse(any(PipelineRun.class))).thenReturn(sampleRunResponse());

        mockMvc.perform(post("/api/v1/devops/pipelines/1/runs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/pipelines/{id}/runs - 실행 목록을 200으로 반환한다")
    void listRuns_shouldReturn200() throws Exception {
        var runs = List.of(TestFixtures.aPipelineRun());
        var pageResult = new PageResponse<>(runs, 0, 20, 1L, 1, false, false);
        when(getPipelineRunsUseCase.listRuns(eq(1L), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(PipelineRun.class))).thenReturn(sampleRunResponse());

        mockMvc.perform(get("/api/v1/devops/pipelines/1/runs")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/pipelines/{id}/runs/{runId} - 실행 상세를 200으로 반환한다")
    void getRunById_shouldReturn200() throws Exception {
        var run = TestFixtures.aPipelineRun();
        when(getPipelineRunsUseCase.getRunById(1L, 1L)).thenReturn(run);
        when(mapper.toResponse(any(PipelineRun.class))).thenReturn(sampleRunResponse());

        mockMvc.perform(get("/api/v1/devops/pipelines/1/runs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/devops/pipelines/{id}/runs/{runId}/cancel - 실행 취소 시 204를 반환한다")
    void cancelRun_shouldReturn204() throws Exception {
        doNothing().when(cancelPipelineRunUseCase).cancel(1L, 1L);

        mockMvc.perform(post("/api/v1/devops/pipelines/1/runs/1/cancel"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/devops/pipelines - name이 blank이면 400을 반환한다")
    void create_shouldReturn400_whenNameBlank() throws Exception {
        var request = new CreatePipelineRequest(
                "", "desc", 1L, 1L, "default",
                "TEKTON", 1L, "main", "pipeline.yaml", "MANUAL", 1L);

        mockMvc.perform(post("/api/v1/devops/pipelines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
