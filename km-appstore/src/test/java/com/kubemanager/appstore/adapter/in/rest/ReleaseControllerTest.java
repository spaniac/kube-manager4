package com.kubemanager.appstore.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.appstore.adapter.in.rest.dto.AppReleaseResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.InstallAppRequest;
import com.kubemanager.appstore.adapter.in.rest.dto.UpgradeAppRequest;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.InstallAppUseCase;
import com.kubemanager.appstore.application.port.in.ListReleasesUseCase;
import com.kubemanager.appstore.application.port.in.UninstallAppUseCase;
import com.kubemanager.appstore.application.port.in.UpgradeAppUseCase;
import com.kubemanager.appstore.support.TestFixtures;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReleaseController 단위 테스트")
class ReleaseControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private InstallAppUseCase installAppUseCase;
    @Mock private UpgradeAppUseCase upgradeAppUseCase;
    @Mock private UninstallAppUseCase uninstallAppUseCase;
    @Mock private ListReleasesUseCase listReleasesUseCase;
    @Mock private AppstoreRestMapper mapper;

    @InjectMocks
    private ReleaseController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/appstore/releases - 릴리스 목록 조회 시 200을 반환한다")
    void listReleases_shouldReturn200() throws Exception {
        var releases = List.of(TestFixtures.anAppRelease());
        var pageResponse = new PageResponse<>(releases, 1, 20, 1L, 1, false, false);
        var releaseResponse = new AppReleaseResponse(
                1L, "my-nginx", "nginx", "1.0.0", "1.0.0",
                1L, "default", "DEPLOYED", "{}", 1, "notes", 1L,
                Instant.now(), Instant.now());

        when(listReleasesUseCase.list(any(), any(), any())).thenReturn(pageResponse);
        when(mapper.toResponse(any(com.kubemanager.appstore.domain.model.AppRelease.class)))
                .thenReturn(releaseResponse);

        mockMvc.perform(get("/api/v1/appstore/releases")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("POST /api/v1/appstore/releases - 앱 설치 시 201을 반환한다")
    void installApp_shouldReturn201() throws Exception {
        var request = new InstallAppRequest("nginx", "1.0.0", "my-nginx", 1L, "default", "{}");
        var release = TestFixtures.anAppRelease();
        var releaseResponse = new AppReleaseResponse(
                1L, "my-nginx", "nginx", "1.0.0", "1.0.0",
                1L, "default", "DEPLOYED", "{}", 1, "notes", 1L,
                Instant.now(), Instant.now());

        when(installAppUseCase.install(any())).thenReturn(release);
        when(mapper.toResponse(release)).thenReturn(releaseResponse);

        mockMvc.perform(post("/api/v1/appstore/releases")
                        .param("installedBy", "1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/appstore/releases/{relName} - 릴리스 상세 조회 시 200을 반환한다")
    void getReleaseDetail_shouldReturn200() throws Exception {
        var release = TestFixtures.anAppRelease();
        var releaseResponse = new AppReleaseResponse(
                1L, "my-nginx", "nginx", "1.0.0", "1.0.0",
                1L, "default", "DEPLOYED", "{}", 1, "notes", 1L,
                Instant.now(), Instant.now());

        when(listReleasesUseCase.getByName("my-nginx", 1L, "default")).thenReturn(release);
        when(mapper.toResponse(release)).thenReturn(releaseResponse);

        mockMvc.perform(get("/api/v1/appstore/releases/my-nginx")
                        .param("clusterId", "1")
                        .param("namespace", "default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("PUT /api/v1/appstore/releases/{relName} - 앱 업그레이드 시 200을 반환한다")
    void upgradeApp_shouldReturn200() throws Exception {
        var request = new UpgradeAppRequest("2.0.0", 1L, "default", "{}");
        var release = TestFixtures.anAppRelease();
        var releaseResponse = new AppReleaseResponse(
                1L, "my-nginx", "nginx", "2.0.0", "2.0.0",
                1L, "default", "DEPLOYED", "{}", 2, "notes", 1L,
                Instant.now(), Instant.now());

        when(upgradeAppUseCase.upgrade(any())).thenReturn(release);
        when(mapper.toResponse(release)).thenReturn(releaseResponse);

        mockMvc.perform(put("/api/v1/appstore/releases/my-nginx")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/appstore/releases/{relName} - 앱 삭제 시 204를 반환한다")
    void uninstallApp_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/appstore/releases/my-nginx")
                        .param("clusterId", "1")
                        .param("namespace", "default"))
                .andExpect(status().isNoContent());

        verify(uninstallAppUseCase).uninstall("my-nginx", 1L, "default");
    }
}
