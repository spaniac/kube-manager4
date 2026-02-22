package com.kubemanager.resource.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.resource.adapter.in.rest.dto.AccessReviewRequest;
import com.kubemanager.resource.adapter.in.rest.dto.AccessReviewResponse;
import com.kubemanager.resource.adapter.in.rest.mapper.ResourceMapper;
import com.kubemanager.resource.application.port.in.CheckAccessUseCase;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccessReviewController MockMvc 테스트")
class AccessReviewControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private CheckAccessUseCase checkAccessUseCase;
    @Mock private ResourceMapper resourceMapper;

    @InjectMocks
    private AccessReviewController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("접근 허용 시 - 200 반환")
    void checkAccess_shouldReturn200_whenAllowed() throws Exception {
        var request = new AccessReviewRequest("default", "pods", "get", "");
        var result = TestFixtures.accessReviewAllowed();
        var response = new AccessReviewResponse(true, null);

        when(checkAccessUseCase.checkAccess(any())).thenReturn(result);
        when(resourceMapper.toAccessReviewResponse(result)).thenReturn(response);

        mockMvc.perform(post("/api/v1/clusters/1/k8s/access-review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("접근 거부 시 - 200 반환 (denied 결과)")
    void checkAccess_shouldReturn200_whenDenied() throws Exception {
        var request = new AccessReviewRequest("default", "pods", "delete", "");
        var result = TestFixtures.accessReviewDenied();
        var response = new AccessReviewResponse(false, "User does not have permission");

        when(checkAccessUseCase.checkAccess(any())).thenReturn(result);
        when(resourceMapper.toAccessReviewResponse(result)).thenReturn(response);

        mockMvc.perform(post("/api/v1/clusters/1/k8s/access-review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("리소스 타입 빈 값 - 400 반환")
    void checkAccess_shouldReturn400_whenResourceBlank() throws Exception {
        var request = new AccessReviewRequest("default", "", "get", "");

        mockMvc.perform(post("/api/v1/clusters/1/k8s/access-review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
