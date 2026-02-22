package com.kubemanager.resource.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.resource.adapter.in.rest.dto.K8sResourceResponse;
import com.kubemanager.resource.adapter.in.rest.dto.ScaleRequest;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.ScaleResourceUseCase;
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

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ScaleController MockMvc 테스트")
class ScaleControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ScaleResourceUseCase scaleResourceUseCase;
    @Mock private ResourceMapper resourceMapper;

    @InjectMocks
    private ScaleController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private K8sResourceResponse aDeploymentResponse() {
        var metadata = new K8sResourceResponse.MetadataResponse(
                "my-deployment", "default", "uid-deploy", "1", null, Map.of(), Map.of());
        return new K8sResourceResponse("apps/v1", "Deployment", metadata, Map.of("replicas", 3), Map.of(), Map.of());
    }

    @Test
    @DisplayName("Deployment 스케일 조정 - 200 반환")
    void scaleDeployment_shouldReturn200_withValidReplicas() throws Exception {
        var request = new ScaleRequest(3);
        var resource = TestFixtures.deployment();

        when(scaleResourceUseCase.scale(any())).thenReturn(resource);
        when(resourceMapper.toResponse(resource)).thenReturn(aDeploymentResponse());

        mockMvc.perform(put("/api/v1/clusters/1/k8s/namespaces/default/deployments/my-deployment/scale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("StatefulSet 스케일 조정 - 200 반환")
    void scaleStatefulSet_shouldReturn200_withValidReplicas() throws Exception {
        var request = new ScaleRequest(2);
        var resource = TestFixtures.deployment();

        when(scaleResourceUseCase.scale(any())).thenReturn(resource);
        when(resourceMapper.toResponse(resource)).thenReturn(aDeploymentResponse());

        mockMvc.perform(put("/api/v1/clusters/1/k8s/namespaces/default/statefulsets/my-sts/scale")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
