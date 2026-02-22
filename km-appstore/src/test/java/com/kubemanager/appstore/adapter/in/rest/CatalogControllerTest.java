package com.kubemanager.appstore.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.appstore.adapter.in.rest.dto.AppTemplateResponse;
import com.kubemanager.appstore.adapter.in.rest.dto.AppVersionResponse;
import com.kubemanager.appstore.adapter.in.rest.mapper.AppstoreRestMapper;
import com.kubemanager.appstore.application.port.in.GetAppDetailUseCase;
import com.kubemanager.appstore.application.port.in.SearchCatalogUseCase;
import com.kubemanager.appstore.support.TestFixtures;
import com.kubemanager.common.core.dto.PageResponse;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("CatalogController 단위 테스트")
class CatalogControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private SearchCatalogUseCase searchCatalogUseCase;
    @Mock private GetAppDetailUseCase getAppDetailUseCase;
    @Mock private AppstoreRestMapper mapper;

    @InjectMocks
    private CatalogController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/appstore/catalog - 카탈로그 검색 시 200을 반환한다")
    void searchCatalog_shouldReturn200() throws Exception {
        var templates = List.of(TestFixtures.anAppTemplate());
        var pageResponse = new PageResponse<>(templates, 1, 20, 1L, 1, false, false);
        var templateResponse = new AppTemplateResponse(
                1L, 1L, "nginx", "NGINX", "desc", null, "networking",
                null, List.of(), List.of("nginx"), false, Instant.now(), Instant.now());

        when(searchCatalogUseCase.search(any(), any(), any())).thenReturn(pageResponse);
        when(mapper.toResponse(any(com.kubemanager.appstore.domain.model.AppTemplate.class)))
                .thenReturn(templateResponse);

        mockMvc.perform(get("/api/v1/appstore/catalog")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/appstore/catalog/{appId} - 앱 상세 조회 시 200을 반환한다")
    void getAppDetail_shouldReturn200() throws Exception {
        var template = TestFixtures.anAppTemplate();
        var templateResponse = new AppTemplateResponse(
                1L, 1L, "nginx", "NGINX", "desc", null, "networking",
                null, List.of(), List.of("nginx"), false, Instant.now(), Instant.now());

        when(getAppDetailUseCase.getById(1L)).thenReturn(template);
        when(mapper.toResponse(template)).thenReturn(templateResponse);

        mockMvc.perform(get("/api/v1/appstore/catalog/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/appstore/catalog/{appId}/versions - 버전 목록 조회 시 200을 반환한다")
    void getAppVersions_shouldReturn200() throws Exception {
        var versions = List.of(TestFixtures.anAppVersion());
        var versionResponse = new AppVersionResponse(
                1L, 1L, "1.0.0", "1.0.0", "readme", "values", null,
                "https://charts.example.com/nginx-1.0.0.tgz", "sha256:abc", true, Instant.now());

        when(getAppDetailUseCase.getVersions(1L)).thenReturn(versions);
        when(mapper.toResponse(any(com.kubemanager.appstore.domain.model.AppVersion.class)))
                .thenReturn(versionResponse);

        mockMvc.perform(get("/api/v1/appstore/catalog/1/versions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/appstore/catalog/{appId}/versions/{ver} - 버전 상세 조회 시 200을 반환한다")
    void getAppVersion_shouldReturn200() throws Exception {
        var version = TestFixtures.anAppVersion();
        var versionResponse = new AppVersionResponse(
                1L, 1L, "1.0.0", "1.0.0", "readme", "values", null,
                "https://charts.example.com/nginx-1.0.0.tgz", "sha256:abc", true, Instant.now());

        when(getAppDetailUseCase.getVersion(1L, "1.0.0")).thenReturn(version);
        when(mapper.toResponse(version)).thenReturn(versionResponse);

        mockMvc.perform(get("/api/v1/appstore/catalog/1/versions/1.0.0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
