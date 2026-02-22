package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.in.ManageChartRepoUseCase;
import com.kubemanager.appstore.application.port.out.ChartRepoPersistencePort;
import com.kubemanager.appstore.domain.model.ChartRepository;
import com.kubemanager.appstore.domain.model.RepoType;
import com.kubemanager.appstore.domain.model.SyncStatus;
import com.kubemanager.appstore.support.TestFixtures;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChartRepoServiceTest {

    @Mock
    private ChartRepoPersistencePort chartRepoPersistencePort;

    @InjectMocks
    private ChartRepoService chartRepoService;

    @Test
    void create_shouldSucceed_whenNameNotDuplicate() {
        var command = new ManageChartRepoUseCase.CreateChartRepoCommand(
                "bitnami", "https://charts.bitnami.com/bitnami", "HELM", null);

        var saved = TestFixtures.aChartRepository(1L, "bitnami");

        when(chartRepoPersistencePort.existsByName("bitnami")).thenReturn(false);
        when(chartRepoPersistencePort.save(any(ChartRepository.class))).thenReturn(saved);

        var result = chartRepoService.create(command);

        assertThat(result.name()).isEqualTo("bitnami");
        verify(chartRepoPersistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameDuplicate() {
        var command = new ManageChartRepoUseCase.CreateChartRepoCommand(
                "bitnami", "https://charts.bitnami.com/bitnami", "HELM", null);

        when(chartRepoPersistencePort.existsByName("bitnami")).thenReturn(true);

        assertThatThrownBy(() -> chartRepoService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void listAll_shouldReturnAllRepos() {
        var repos = List.of(
                TestFixtures.aChartRepository(1L, "bitnami"),
                TestFixtures.aChartRepository(2L, "stable")
        );
        when(chartRepoPersistencePort.findAll()).thenReturn(repos);

        var result = chartRepoService.listAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void delete_shouldSucceed_whenRepoExists() {
        var repo = TestFixtures.aChartRepository(1L, "bitnami");
        when(chartRepoPersistencePort.findById(1L)).thenReturn(Optional.of(repo));

        chartRepoService.delete(1L);

        verify(chartRepoPersistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenRepoNotExists() {
        when(chartRepoPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chartRepoService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void sync_shouldSucceed_whenRepoExistsAndNotSyncing() {
        var repo = TestFixtures.aChartRepository(1L, "bitnami");
        when(chartRepoPersistencePort.findById(1L)).thenReturn(Optional.of(repo));
        when(chartRepoPersistencePort.save(any(ChartRepository.class))).thenAnswer(inv -> inv.getArgument(0));

        chartRepoService.sync(1L);

        verify(chartRepoPersistencePort).save(any());
    }

    @Test
    void sync_shouldThrowNotFound_whenRepoNotExists() {
        when(chartRepoPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> chartRepoService.sync(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void sync_shouldThrowConflict_whenAlreadySyncing() {
        var syncingRepo = new ChartRepository(
                1L, "bitnami", "https://charts.bitnami.com/bitnami",
                RepoType.HELM, null, true, null,
                SyncStatus.SYNCING, Instant.now(), Instant.now()
        );
        when(chartRepoPersistencePort.findById(1L)).thenReturn(Optional.of(syncingRepo));

        assertThatThrownBy(() -> chartRepoService.sync(1L))
                .isInstanceOf(ConflictException.class);
    }
}
