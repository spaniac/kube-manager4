package com.kubemanager.resource.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.resource.adapter.in.rest.dto.CreateResourceRequest;
import com.kubemanager.resource.adapter.in.rest.dto.K8sResourceResponse;
import com.kubemanager.resource.adapter.in.rest.dto.UpdateResourceRequest;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.CreateResourceUseCase;
import com.kubemanager.resource.application.port.in.DeleteResourceUseCase;
import com.kubemanager.resource.application.port.in.GetResourceUseCase;
import com.kubemanager.resource.application.port.in.ListResourcesUseCase;
import com.kubemanager.resource.application.port.in.UpdateResourceUseCase;
import com.kubemanager.resource.support.TestFixtures;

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
@DisplayName("ResourceController 단위 테스트")
class ResourceControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ListResourcesUseCase listResourcesUseCase;
    @Mock private GetResourceUseCase getResourceUseCase;
    @Mock private CreateResourceUseCase createResourceUseCase;
    @Mock private UpdateResourceUseCase updateResourceUseCase;
    @Mock private DeleteResourceUseCase deleteResourceUseCase;
    @Mock private ResourceMapper resourceMapper;

    @InjectMocks
    private ResourceController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private K8sResourceResponse sampleResponse() {
        return new K8sResourceResponse(
                "apps/v1", "Deployment",
                new K8sResourceResponse.MetadataResponse(
                        "my-deployment", "default", "uid-1", "1",
                        Instant.now(), Map.of(), Map.of()),
                Map.of("replicas", 3),
                Map.of("availableReplicas", 3),
                Map.of()
        );
    }

    @Test
    @DisplayName("GET /namespaces - 네임스페이스 목록을 200으로 반환한다")
    void listNamespaces_shouldReturn200() throws Exception {
        when(listResourcesUseCase.listNamespaces("cluster-1"))
                .thenReturn(List.of(TestFixtures.defaultK8sResource()));
        when(resourceMapper.toResponseList(any())).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/clusters/cluster-1/k8s/namespaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /namespaces/{ns}/{resource} - 리소스 목록을 200으로 반환한다")
    void listResources_shouldReturn200() throws Exception {
        when(listResourcesUseCase.listResources(any()))
                .thenReturn(List.of(TestFixtures.deployment()));
        when(resourceMapper.toResponseList(any())).thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/v1/clusters/cluster-1/k8s/namespaces/default/deployments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /namespaces/{ns}/{resource}/{name} - 단일 리소스를 200으로 반환한다")
    void getResource_shouldReturn200() throws Exception {
        when(getResourceUseCase.getResource(any())).thenReturn(TestFixtures.deployment());
        when(resourceMapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/clusters/cluster-1/k8s/namespaces/default/deployments/my-deployment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /namespaces/{ns}/{resource} - 리소스 생성 시 201을 반환한다")
    void createResource_shouldReturn201() throws Exception {
        var request = new CreateResourceRequest(Map.of("kind", "Deployment", "apiVersion", "apps/v1"));
        when(createResourceUseCase.createResource(any())).thenReturn(TestFixtures.deployment());
        when(resourceMapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/clusters/cluster-1/k8s/namespaces/default/deployments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("PUT /namespaces/{ns}/{resource}/{name} - 리소스 업데이트 시 200을 반환한다")
    void updateResource_shouldReturn200() throws Exception {
        var request = new UpdateResourceRequest(Map.of("kind", "Deployment", "apiVersion", "apps/v1"));
        when(updateResourceUseCase.updateResource(any())).thenReturn(TestFixtures.deployment());
        when(resourceMapper.toResponse(any())).thenReturn(sampleResponse());

        mockMvc.perform(put("/api/v1/clusters/cluster-1/k8s/namespaces/default/deployments/my-deployment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /namespaces/{ns}/{resource}/{name} - 리소스 삭제 시 204를 반환한다")
    void deleteResource_shouldReturn204() throws Exception {
        doNothing().when(deleteResourceUseCase).deleteResource(any());

        mockMvc.perform(delete("/api/v1/clusters/cluster-1/k8s/namespaces/default/deployments/my-deployment"))
                .andExpect(status().isNoContent());
    }
}
