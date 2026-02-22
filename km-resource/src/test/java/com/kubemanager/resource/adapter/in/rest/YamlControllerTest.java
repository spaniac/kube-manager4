package com.kubemanager.resource.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.resource.adapter.in.rest.dto.ApplyResultResponse;
import com.kubemanager.resource.adapter.in.rest.dto.DryRunResultResponse;
import com.kubemanager.resource.adapter.in.rest.dto.YamlRequest;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.ApplyYamlUseCase;
import com.kubemanager.resource.application.port.in.DryRunUseCase;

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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("YamlController MockMvc 테스트")
class YamlControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ApplyYamlUseCase applyYamlUseCase;
    @Mock private DryRunUseCase dryRunUseCase;
    @Mock private ResourceMapper resourceMapper;

    @InjectMocks
    private YamlController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private static final String SAMPLE_YAML =
            "apiVersion: v1\nkind: ConfigMap\nmetadata:\n  name: test-cm\n  namespace: default\n";

    @Test
    @DisplayName("YAML 적용 - 200 반환")
    void applyYaml_shouldReturn200_withValidYaml() throws Exception {
        var request = new YamlRequest(SAMPLE_YAML);
        var applyResult = new ApplyYamlUseCase.ApplyResult("ConfigMap", "test-cm", "default", "created");
        var applyResponse = new ApplyResultResponse("ConfigMap", "test-cm", "default", "created");

        when(applyYamlUseCase.applyYaml(any())).thenReturn(List.of(applyResult));
        when(resourceMapper.toApplyResultResponseList(any())).thenReturn(List.of(applyResponse));

        mockMvc.perform(post("/api/v1/clusters/1/k8s/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("Dry-run - 200 반환")
    void dryRun_shouldReturn200_withValidYaml() throws Exception {
        var request = new YamlRequest(SAMPLE_YAML);
        var dryRunResult = new DryRunUseCase.DryRunResult("ConfigMap", "test-cm", "default", true, null);
        var dryRunResponse = new DryRunResultResponse("ConfigMap", "test-cm", "default", true, null);

        when(dryRunUseCase.dryRun(any())).thenReturn(List.of(dryRunResult));
        when(resourceMapper.toDryRunResultResponseList(any())).thenReturn(List.of(dryRunResponse));

        mockMvc.perform(post("/api/v1/clusters/1/k8s/dry-run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("빈 YAML 적용 - 400 반환")
    void applyYaml_shouldReturn400_whenYamlBlank() throws Exception {
        var request = new YamlRequest("");

        mockMvc.perform(post("/api/v1/clusters/1/k8s/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
