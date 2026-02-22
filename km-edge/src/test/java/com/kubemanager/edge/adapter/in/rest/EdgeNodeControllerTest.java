package com.kubemanager.edge.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeResponse;
import com.kubemanager.edge.adapter.in.rest.dto.OnboardRequest;
import com.kubemanager.edge.adapter.in.rest.dto.OnboardResponse;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.GetEdgeNodeDetailUseCase;
import com.kubemanager.edge.application.port.in.ListEdgeNodesUseCase;
import com.kubemanager.edge.application.port.in.OnboardEdgeNodeUseCase;
import com.kubemanager.edge.application.port.in.RemoveEdgeNodeUseCase;
import com.kubemanager.edge.support.TestFixtures;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("EdgeNodeController 단위 테스트")
class EdgeNodeControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private ListEdgeNodesUseCase listEdgeNodesUseCase;
    @Mock private GetEdgeNodeDetailUseCase getEdgeNodeDetailUseCase;
    @Mock private OnboardEdgeNodeUseCase onboardEdgeNodeUseCase;
    @Mock private RemoveEdgeNodeUseCase removeEdgeNodeUseCase;
    @Mock private EdgeRestMapper mapper;

    @InjectMocks
    private EdgeNodeController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/edge/nodes - 엣지 노드 목록을 200으로 반환한다")
    void listEdgeNodes_shouldReturn200() throws Exception {
        var node = TestFixtures.anEdgeNode();
        var response = new EdgeNodeResponse("edge-node-01", "uid-001", "ONLINE",
                "1.15.0", "1.28.0", "amd64", "linux", "us-west-1", "zone-a",
                Instant.now(), Map.of());

        when(listEdgeNodesUseCase.listEdgeNodes(1L)).thenReturn(List.of(node));
        when(mapper.toNodeResponse(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/edge/nodes").param("clusterId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("edge-node-01"));
    }

    @Test
    @DisplayName("GET /api/v1/edge/nodes/{nodeName} - 엣지 노드 상세를 200으로 반환한다")
    void getEdgeNode_shouldReturn200() throws Exception {
        var node = TestFixtures.anEdgeNode();
        var response = new EdgeNodeDetailResponse("edge-node-01", "uid-001", "ONLINE",
                "1.15.0", "1.28.0", "amd64", "linux", "us-west-1", "zone-a",
                new EdgeNodeDetailResponse.ResourcesResponse("4", "8Gi", "110"),
                new EdgeNodeDetailResponse.ResourcesResponse("4", "8Gi", "110"),
                Instant.now(), Map.of());

        when(getEdgeNodeDetailUseCase.getEdgeNodeDetail(1L, "edge-node-01")).thenReturn(node);
        when(mapper.toNodeDetailResponse(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/edge/nodes/edge-node-01").param("clusterId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("edge-node-01"));
    }

    @Test
    @DisplayName("POST /api/v1/edge/nodes/onboard - 온보딩 시 201을 반환한다")
    void onboard_shouldReturn201() throws Exception {
        var request = new OnboardRequest(1L, "edge-node-new", "us-west-1", "zone-a", Map.of());
        var onboardResult = new OnboardEdgeNodeUseCase.OnboardResult(
                "test-token", Instant.now().plusSeconds(3600), "10.0.0.1:10000",
                "keadm join --cloudcore-ipport=10.0.0.1:10000 --token=test-token", "edge-node-new");
        var response = new OnboardResponse("test-token", Instant.now().plusSeconds(3600),
                "10.0.0.1:10000", "keadm join...", "edge-node-new");

        when(onboardEdgeNodeUseCase.onboard(any())).thenReturn(onboardResult);
        when(mapper.toOnboardResponse(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/edge/nodes/onboard")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.token").value("test-token"));
    }

    @Test
    @DisplayName("DELETE /api/v1/edge/nodes/{nodeName} - 엣지 노드 제거 시 204를 반환한다")
    void removeEdgeNode_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/edge/nodes/edge-node-01").param("clusterId", "1"))
                .andExpect(status().isNoContent());

        verify(removeEdgeNodeUseCase).removeEdgeNode(1L, "edge-node-01");
    }
}
