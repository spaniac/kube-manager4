package com.kubemanager.devops.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.in.rest.dto.CreateCredentialRequest;
import com.kubemanager.devops.adapter.in.rest.dto.CreateGitRepositoryRequest;
import com.kubemanager.devops.adapter.in.rest.dto.CredentialResponse;
import com.kubemanager.devops.adapter.in.rest.dto.GitRepositoryResponse;
import com.kubemanager.devops.adapter.in.rest.mapper.DevopsRestMapper;
import com.kubemanager.devops.application.port.in.ManageCredentialUseCase;
import com.kubemanager.devops.application.port.in.ManageGitRepositoryUseCase;
import com.kubemanager.devops.domain.model.GitCredential;
import com.kubemanager.devops.domain.model.GitRepository;
import com.kubemanager.devops.support.TestFixtures;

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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("GitRepositoryController 단위 테스트")
class GitRepositoryControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManageGitRepositoryUseCase manageGitRepositoryUseCase;
    @Mock private ManageCredentialUseCase manageCredentialUseCase;
    @Mock private DevopsRestMapper mapper;

    @InjectMocks
    private GitRepositoryController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    private GitRepositoryResponse sampleRepoResponse() {
        return new GitRepositoryResponse(
                1L, "test-repo", "https://github.com/test/repo.git",
                "GITHUB", "main", 1L, 1L, null, Instant.now(), Instant.now()
        );
    }

    private CredentialResponse sampleCredResponse() {
        return new CredentialResponse(
                1L, "test-cred", 1L, "TOKEN", 1L, Instant.now(), Instant.now()
        );
    }

    @Test
    @DisplayName("POST /api/v1/devops/git-repositories - Git 저장소 생성 시 201을 반환한다")
    void createRepository_shouldReturn201() throws Exception {
        var request = new CreateGitRepositoryRequest(
                "new-repo", "https://github.com/test/repo.git",
                "GITHUB", "main", 1L, 1L);
        var repo = TestFixtures.aGitRepository(1L, "new-repo");

        when(manageGitRepositoryUseCase.create(any())).thenReturn(repo);
        when(mapper.toResponse(any(GitRepository.class))).thenReturn(sampleRepoResponse());

        mockMvc.perform(post("/api/v1/devops/git-repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/git-repositories - Git 저장소 목록을 200으로 반환한다")
    void listRepositories_shouldReturn200() throws Exception {
        var repos = List.of(TestFixtures.aGitRepository());
        var pageResult = new PageResponse<>(repos, 0, 20, 1L, 1, false, false);
        when(manageGitRepositoryUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(GitRepository.class))).thenReturn(sampleRepoResponse());

        mockMvc.perform(get("/api/v1/devops/git-repositories")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/devops/git-repositories/{id} - Git 저장소 삭제 시 204를 반환한다")
    void deleteRepository_shouldReturn204() throws Exception {
        doNothing().when(manageGitRepositoryUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/devops/git-repositories/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/devops/credentials - 자격증명 생성 시 201을 반환한다")
    void createCredential_shouldReturn201() throws Exception {
        var request = new CreateCredentialRequest(
                "new-cred", 1L, "TOKEN", "token-data", 1L);
        var credential = TestFixtures.aCredential(1L, "new-cred");

        when(manageCredentialUseCase.create(any())).thenReturn(credential);
        when(mapper.toResponse(any(GitCredential.class))).thenReturn(sampleCredResponse());

        mockMvc.perform(post("/api/v1/devops/credentials")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /api/v1/devops/credentials - 자격증명 목록을 200으로 반환한다")
    void listCredentials_shouldReturn200() throws Exception {
        var creds = List.of(TestFixtures.aCredential());
        var pageResult = new PageResponse<>(creds, 0, 20, 1L, 1, false, false);
        when(manageCredentialUseCase.list(any(), any())).thenReturn(pageResult);
        when(mapper.toResponse(any(GitCredential.class))).thenReturn(sampleCredResponse());

        mockMvc.perform(get("/api/v1/devops/credentials")
                        .param("page", "1").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("DELETE /api/v1/devops/credentials/{id} - 자격증명 삭제 시 204를 반환한다")
    void deleteCredential_shouldReturn204() throws Exception {
        doNothing().when(manageCredentialUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/devops/credentials/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/v1/devops/git-repositories - name이 blank이면 400을 반환한다")
    void createRepository_shouldReturn400_whenNameBlank() throws Exception {
        var request = new CreateGitRepositoryRequest(
                "", "https://github.com/test/repo.git",
                "GITHUB", "main", 1L, 1L);

        mockMvc.perform(post("/api/v1/devops/git-repositories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
