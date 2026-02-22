package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.in.InstallAppUseCase;
import com.kubemanager.appstore.application.port.in.UpgradeAppUseCase;
import com.kubemanager.appstore.application.port.out.AppReleasePersistencePort;
import com.kubemanager.appstore.application.port.out.AppstoreEventPort;
import com.kubemanager.appstore.application.port.out.ClusterServicePort;
import com.kubemanager.appstore.application.port.out.HelmClientPort;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.appstore.domain.model.ReleaseStatus;
import com.kubemanager.appstore.support.TestFixtures;
import com.kubemanager.common.core.dto.PageResponse;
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
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReleaseServiceTest {

    @Mock
    private AppReleasePersistencePort releasePersistencePort;

    @Mock
    private HelmClientPort helmClientPort;

    @Mock
    private ClusterServicePort clusterServicePort;

    @Mock
    private AppstoreEventPort eventPort;

    @InjectMocks
    private ReleaseService releaseService;

    @Test
    void install_shouldSucceed_whenClusterExistsAndReleaseNotDuplicate() {
        var command = new InstallAppUseCase.InstallCommand(
                "nginx", "1.0.0", "my-nginx", 1L, "default", "{}", 1L);

        var helmRelease = new AppRelease(
                null, "my-nginx", null, "nginx", "1.0.0", "1.0.0",
                1L, "default", null, ReleaseStatus.DEPLOYED, "{}",
                1, "Install complete", null, Instant.now(), Instant.now());

        var saved = TestFixtures.anAppRelease(1L, "my-nginx");

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(releasePersistencePort.existsByReleaseNameAndClusterIdAndNamespace("my-nginx", 1L, "default"))
                .thenReturn(false);
        when(helmClientPort.install(anyString(), anyString(), anyString(), anyLong(), anyString(), any()))
                .thenReturn(helmRelease);
        when(releasePersistencePort.save(any(AppRelease.class))).thenReturn(saved);

        var result = releaseService.install(command);

        assertThat(result.releaseName()).isEqualTo("my-nginx");
        verify(eventPort).publish(any());
    }

    @Test
    void install_shouldThrowNotFound_whenClusterNotExists() {
        var command = new InstallAppUseCase.InstallCommand(
                "nginx", "1.0.0", "my-nginx", 99L, "default", null, 1L);

        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> releaseService.install(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void install_shouldThrowConflict_whenReleaseAlreadyExists() {
        var command = new InstallAppUseCase.InstallCommand(
                "nginx", "1.0.0", "my-nginx", 1L, "default", null, 1L);

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(releasePersistencePort.existsByReleaseNameAndClusterIdAndNamespace("my-nginx", 1L, "default"))
                .thenReturn(true);

        assertThatThrownBy(() -> releaseService.install(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void upgrade_shouldSucceed_whenReleaseExists() {
        var command = new UpgradeAppUseCase.UpgradeCommand(
                "my-nginx", "2.0.0", "{}", 1L, "default");

        var existing = TestFixtures.anAppRelease(1L, "my-nginx");

        var helmRelease = new AppRelease(
                null, "my-nginx", null, null, "2.0.0", "2.0.0",
                1L, "default", null, ReleaseStatus.DEPLOYED, "{}",
                2, "Upgrade complete", null, Instant.now(), Instant.now());

        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("my-nginx", 1L, "default"))
                .thenReturn(Optional.of(existing));
        when(helmClientPort.upgrade(anyString(), anyString(), anyLong(), anyString(), any()))
                .thenReturn(helmRelease);
        when(releasePersistencePort.save(any(AppRelease.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = releaseService.upgrade(command);

        assertThat(result.chartVersion()).isEqualTo("2.0.0");
        assertThat(result.revision()).isEqualTo(2);
        verify(eventPort).publish(any());
    }

    @Test
    void upgrade_shouldThrowNotFound_whenReleaseNotExists() {
        var command = new UpgradeAppUseCase.UpgradeCommand(
                "nonexistent", "2.0.0", null, 1L, "default");

        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("nonexistent", 1L, "default"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> releaseService.upgrade(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void uninstall_shouldSucceed_whenReleaseExists() {
        var existing = TestFixtures.anAppRelease(1L, "my-nginx");

        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("my-nginx", 1L, "default"))
                .thenReturn(Optional.of(existing));

        releaseService.uninstall("my-nginx", 1L, "default");

        verify(helmClientPort).uninstall("my-nginx", 1L, "default");
        verify(releasePersistencePort).deleteById(1L);
        verify(eventPort).publish(any());
    }

    @Test
    void uninstall_shouldThrowNotFound_whenReleaseNotExists() {
        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("nonexistent", 1L, "default"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> releaseService.uninstall("nonexistent", 1L, "default"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var releases = List.of(TestFixtures.anAppRelease(1L, "my-nginx"));
        var pageResponse = new PageResponse<>(releases, 1, 20, 1L, 1, false, false);
        when(releasePersistencePort.findAll(any(), any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = releaseService.list(pageRequest, 1L, "default");

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalItems()).isEqualTo(1L);
    }

    @Test
    void getByName_shouldReturnRelease_whenExists() {
        var release = TestFixtures.anAppRelease(1L, "my-nginx");
        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("my-nginx", 1L, "default"))
                .thenReturn(Optional.of(release));

        var result = releaseService.getByName("my-nginx", 1L, "default");

        assertThat(result.releaseName()).isEqualTo("my-nginx");
    }

    @Test
    void getByName_shouldThrowNotFound_whenNotExists() {
        when(releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace("nonexistent", 1L, "default"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> releaseService.getByName("nonexistent", 1L, "default"))
                .isInstanceOf(NotFoundException.class);
    }
}
