package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.ManageGitRepositoryUseCase;
import com.kubemanager.devops.application.port.out.DevopsEventPort;
import com.kubemanager.devops.application.port.out.GitRepositoryPersistencePort;
import com.kubemanager.devops.domain.model.GitProvider;
import com.kubemanager.devops.domain.model.GitRepository;
import com.kubemanager.devops.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GitRepositoryServiceTest {

    @Mock
    private GitRepositoryPersistencePort persistencePort;

    @Mock
    private DevopsEventPort eventPort;

    @InjectMocks
    private GitRepositoryService gitRepositoryService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new ManageGitRepositoryUseCase.CreateGitRepositoryCommand(
                "new-repo", "https://github.com/test/repo.git",
                GitProvider.GITHUB, "main", 1L, 1L);
        var saved = TestFixtures.aGitRepository(1L, "new-repo");

        when(persistencePort.existsByNameAndWorkspaceId("new-repo", 1L)).thenReturn(false);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = gitRepositoryService.create(command);

        assertThat(result.name()).isEqualTo("new-repo");
        verify(persistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameDuplicate() {
        var command = new ManageGitRepositoryUseCase.CreateGitRepositoryCommand(
                "existing", "https://github.com/test/existing.git",
                GitProvider.GITHUB, "main", 1L, 1L);

        when(persistencePort.existsByNameAndWorkspaceId("existing", 1L)).thenReturn(true);

        assertThatThrownBy(() -> gitRepositoryService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void create_shouldUseDefaultBranch_whenBranchIsNull() {
        var command = new ManageGitRepositoryUseCase.CreateGitRepositoryCommand(
                "repo", "https://github.com/test/repo.git",
                GitProvider.GITHUB, null, 1L, 1L);
        var saved = TestFixtures.aGitRepository(1L, "repo");

        when(persistencePort.existsByNameAndWorkspaceId("repo", 1L)).thenReturn(false);
        when(persistencePort.save(any(GitRepository.class))).thenAnswer(inv -> {
            GitRepository arg = inv.getArgument(0);
            assertThat(arg.defaultBranch()).isEqualTo("main");
            return saved;
        });

        gitRepositoryService.create(command);

        verify(persistencePort).save(any());
    }

    @Test
    void getById_shouldReturnRepository_whenExists() {
        var repo = TestFixtures.aGitRepository(1L, "repo");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(repo));

        var result = gitRepositoryService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("repo");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gitRepositoryService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var repos = List.of(TestFixtures.aGitRepository(1L, "repo1"));
        var pageResponse = new PageResponse<>(repos, 0, 20, 1L, 1, false, false);
        when(persistencePort.findAll(any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = gitRepositoryService.list(pageRequest, 1L);

        assertThat(result.items()).hasSize(1);
    }

    @Test
    void delete_shouldDeleteById_whenRepositoryExists() {
        var repo = TestFixtures.aGitRepository(1L, "repo");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(repo));

        gitRepositoryService.delete(1L);

        verify(persistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenRepositoryNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gitRepositoryService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
