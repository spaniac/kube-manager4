package com.kubemanager.devops.adapter.in.rest;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.ArgoCDApplicationResponse;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.GetArgoCDAppsUseCase;
import com.kubemanager.devops.application.port.in.SyncArgoCDAppUseCase;
import com.kubemanager.devops.domain.model.ArgoCDApplication;
import com.kubemanager.devops.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ArgoCDController 단위 테스트")
class ArgoCDControllerTest {

    private MockMvc mockMvc;

    @Mock private GetArgoCDAppsUseCase getArgoCDAppsUseCase;
    @Mock private SyncArgoCDAppUseCase syncArgoCDAppUseCase;
    @Mock private DevopsRestMapper mapper;

    @InjectMocks
    private ArgoCDController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private ArgoCDApplicationResponse sampleResponse() {
        return new ArgoCDApplicationResponse(
                1L, "test-app", 1L, 1L, "default", "test-app-argocd",
                "https://github.com/test/repo.git", "k8s/",
                "Synced", "Healthy", Instant.now(), Instant.now(), Instant.now()
        );
    }

    @Test
    @DisplayName("GET /api/v1/devops/argocd/applications - ArgoCD 앱 목록을 200으로 반환한다")
    void list_shouldReturn200() throws Exception {
        var apps = List.of(TestFixtures.anArgoCDApplication());
        var pageResult = new PageResponse<>(apps, 0, 20, 1L, 1, false, false);
        when(getArgoCDAppsUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(ArgoCDApplication.class))).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/devops/argocd/applications")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/devops/argocd/applications/{appName}/sync - ArgoCD 앱 동기화 시 200을 반환한다")
    void sync_shouldReturn200() throws Exception {
        var app = TestFixtures.anArgoCDApplication(1L, "my-app");
        when(syncArgoCDAppUseCase.sync("my-app")).thenReturn(app);
        when(mapper.toResponse(any(ArgoCDApplication.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/v1/devops/argocd/applications/my-app/sync"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
