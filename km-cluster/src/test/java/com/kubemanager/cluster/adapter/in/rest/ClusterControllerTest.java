package com.kubemanager.cluster.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.cluster.adapter.in.rest.dto.ClusterResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.ClusterSummaryResponse;
import com.kubemanager.cluster.adapter.in.rest.dto.RegisterClusterRequest;
import com.kubemanager.cluster.adapter.in.rest.dto.UpdateClusterRequest;
import com.kubemanager.cluster.adapter.in.rest.mapper.ClusterDtoMapper;
import com.kubemanager.cluster.application.port.in.DeregisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterSummaryUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterUseCase;
import com.kubemanager.cluster.application.port.in.HealthCheckUseCase;
import com.kubemanager.cluster.application.port.in.ListClustersUseCase;
import com.kubemanager.cluster.application.port.in.RegisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.UpdateClusterUseCase;
import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.cluster.support.TestFixtures;
import com.kubemanager.common.core.dto.PageResponse;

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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClusterController 단위 테스트")
class ClusterControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private RegisterClusterUseCase registerClusterUseCase;
    @Mock private DeregisterClusterUseCase deregisterClusterUseCase;
    @Mock private GetClusterUseCase getClusterUseCase;
    @Mock private ListClustersUseCase listClustersUseCase;
    @Mock private UpdateClusterUseCase updateClusterUseCase;
    @Mock private HealthCheckUseCase healthCheckUseCase;
    @Mock private GetClusterSummaryUseCase getClusterSummaryUseCase;
    @Mock private ClusterDtoMapper mapper;

    @InjectMocks
    private ClusterController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private ClusterResponse sampleResponse() {
        return new ClusterResponse(
                1L, "test-cluster", "Test Cluster", "A test cluster",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                "https://kubernetes.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 3,
                Instant.now(), Map.of(), 1L, Instant.now(), Instant.now()
        );
    }

    @Test
    @DisplayName("GET /api/v1/clusters - 클러스터 목록을 200으로 반환한다")
    void listClusters_shouldReturn200() throws Exception {
        var pageResult = new PageResponse<>(List.of(TestFixtures.connectedCluster()), 0, 20, 1L, 1, false, false);
        when(listClustersUseCase.list(any(), isNull(), isNull(), isNull(), isNull()))
                .thenReturn(pageResult);
        when(mapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/clusters").param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/clusters/{id} - 단일 클러스터를 200으로 반환한다")
    void getCluster_shouldReturn200() throws Exception {
        when(getClusterUseCase.getById(1L)).thenReturn(TestFixtures.connectedCluster());
        when(mapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/clusters/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/clusters - 클러스터 등록 시 201을 반환한다")
    void registerCluster_shouldReturn201() throws Exception {
        var request = new RegisterClusterRequest(
                "new-cluster", "New Cluster", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(), Map.of());
        when(registerClusterUseCase.register(any())).thenReturn(TestFixtures.connectedCluster());
        when(mapper.toCommand(any())).thenReturn(new RegisterClusterUseCase.RegisterClusterCommand(
                "new-cluster", "New Cluster", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(), Map.of()));
        when(mapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/clusters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/clusters - name이 blank이면 400을 반환한다")
    void registerCluster_shouldReturn400_whenNameBlank() throws Exception {
        var request = new RegisterClusterRequest(
                "", "Display", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(), Map.of());

        mockMvc.perform(post("/api/v1/clusters")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/v1/clusters/{id} - 클러스터 업데이트 시 200을 반환한다")
    void updateCluster_shouldReturn200() throws Exception {
        var request = new UpdateClusterRequest("Updated Cluster", "updated desc", Map.of());
        when(updateClusterUseCase.update(any())).thenReturn(TestFixtures.connectedCluster());
        when(mapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/clusters/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/clusters/{id} - 클러스터 삭제 시 204를 반환한다")
    void deregisterCluster_shouldReturn204() throws Exception {
        doNothing().when(deregisterClusterUseCase).deregister(1L);

        mockMvc.perform(delete("/api/v1/clusters/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/clusters/{id}/health-check - 헬스체크 시 200을 반환한다")
    void healthCheck_shouldReturn200() throws Exception {
        when(healthCheckUseCase.checkHealth(1L)).thenReturn(TestFixtures.connectedCluster());
        when(mapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/clusters/1/health-check"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/clusters/summary - 클러스터 요약을 200으로 반환한다")
    void getClusterSummary_shouldReturn200() throws Exception {
        var summary = new GetClusterSummaryUseCase.ClusterSummary(3, 2, 9, 50, 45, 30.0, 60.0, Map.of());
        when(getClusterSummaryUseCase.getSummary()).thenReturn(summary);
        when(mapper.toSummaryResponse(any())).thenReturn(
                new ClusterSummaryResponse(3, 2, 9, 50, 45, 30.0, 60.0, Map.of()));

        mockMvc.perform(get("/api/v1/clusters/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
