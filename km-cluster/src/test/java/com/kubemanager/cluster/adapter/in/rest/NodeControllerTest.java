package com.kubemanager.cluster.adapter.in.rest;

import com.kubemanager.cluster.adapter.in.rest.dto.NodeResponse;
import com.kubemanager.cluster.adapter.in.rest.mapper.ClusterDtoMapper;
import com.kubemanager.cluster.application.port.in.ListNodesUseCase;
import com.kubemanager.cluster.domain.model.NodeResources;
import com.kubemanager.cluster.domain.model.NodeStatus;
import com.kubemanager.cluster.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("NodeController MockMvc 테스트")
class NodeControllerTest {

    private MockMvc mockMvc;

    @Mock private ListNodesUseCase listNodesUseCase;
    @Mock private ClusterDtoMapper mapper;

    @InjectMocks
    private NodeController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private NodeResponse aNodeResponse() {
        return new NodeResponse(
                "node-1", NodeStatus.READY, List.of("worker"),
                "v1.28.0", "Ubuntu 22.04", "containerd://1.7.0",
                new NodeResources("2", "4Gi", "110"),
                new NodeResources("1", "2Gi", "50"),
                Map.of("kubernetes.io/hostname", "node-1"));
    }

    @Test
    @DisplayName("노드 목록 조회 - 200 반환")
    void listNodes_shouldReturn200() throws Exception {
        var nodes = List.of(TestFixtures.defaultNode(), TestFixtures.masterNode());

        when(listNodesUseCase.listNodes(anyLong())).thenReturn(nodes);
        when(mapper.toNodeResponseList(nodes)).thenReturn(List.of(aNodeResponse(), aNodeResponse()));

        mockMvc.perform(get("/api/v1/clusters/1/nodes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("노드 상세 조회 - 200 반환")
    void getNode_shouldReturn200_whenExists() throws Exception {
        var node = TestFixtures.defaultNode();

        when(listNodesUseCase.getNode(1L, "node-1")).thenReturn(node);
        when(mapper.toNodeResponse(node)).thenReturn(aNodeResponse());

        mockMvc.perform(get("/api/v1/clusters/1/nodes/node-1"))
                .andExpect(status().isOk());
    }
}
