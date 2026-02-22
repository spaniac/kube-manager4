package com.kubemanager.appstore.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.appstore.adapter.in.rest.dto.ChartRepoResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.CreateChartRepoRequest;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.ManageChartRepoUseCase;
import com.kubemanager.appstore.application.port.in.SyncChartRepoUseCase;
import com.kubemanager.appstore.support.TestFixtures;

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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ChartRepoController 단위 테스트")
class ChartRepoControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private ManageChartRepoUseCase manageChartRepoUseCase;
    @Mock private SyncChartRepoUseCase syncChartRepoUseCase;
    @Mock private AppstoreRestMapper mapper;

    @InjectMocks
    private ChartRepoController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/appstore/repositories - 레포지토리 목록 조회 시 200을 반환한다")
    void listRepos_shouldReturn200() throws Exception {
        var repos = List.of(TestFixtures.aChartRepository());
        var repoResponse = new ChartRepoResponse(
                1L, "bitnami", "https://charts.bitnami.com/bitnami",
                "HELM", true, Instant.now(), "SYNCED", Instant.now(), Instant.now());

        when(manageChartRepoUseCase.listAll()).thenReturn(repos);
        when(mapper.toResponse(any(com.kubemanager.appstore.domain.model.ChartRepository.class)))
                .thenReturn(repoResponse);

        mockMvc.perform(get("/api/v1/appstore/repositories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/appstore/repositories - 레포지토리 생성 시 201을 반환한다")
    void createRepo_shouldReturn201() throws Exception {
        var request = new CreateChartRepoRequest(
                "bitnami", "https://charts.bitnami.com/bitnami", "HELM", null);
        var repo = TestFixtures.aChartRepository();
        var repoResponse = new ChartRepoResponse(
                1L, "bitnami", "https://charts.bitnami.com/bitnami",
                "HELM", true, Instant.now(), "PENDING", Instant.now(), Instant.now());

        when(manageChartRepoUseCase.create(any())).thenReturn(repo);
        when(mapper.toResponse(repo)).thenReturn(repoResponse);

        mockMvc.perform(post("/api/v1/appstore/repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/appstore/repositories/{repoId} - 레포지토리 삭제 시 204를 반환한다")
    void deleteRepo_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/appstore/repositories/1"))
                .andExpect(status().isNoContent());

        verify(manageChartRepoUseCase).delete(1L);
    }

    @Test
    @DisplayName("POST /api/v1/appstore/repositories/{repoId}/sync - 레포지토리 동기화 시 202를 반환한다")
    void syncRepo_shouldReturn202() throws Exception {
        mockMvc.perform(post("/api/v1/appstore/repositories/1/sync"))
                .andExpect(status().isAccepted());

        verify(syncChartRepoUseCase).sync(1L);
    }
}
