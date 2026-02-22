package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.ManageDashboardUseCase;
import com.kubemanager.monitor.application.port.out.DashboardPersistencePort;
import com.kubemanager.monitor.domain.model.Dashboard;
import com.kubemanager.monitor.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DashboardPersistencePort persistencePort;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new ManageDashboardUseCase.CreateDashboardCommand(
                "new-dash", "New Dashboard", 1L, false, Collections.emptyList(), 1L);
        var saved = TestFixtures.aDashboard(1L, "new-dash");

        when(persistencePort.existsByNameAndClusterId("new-dash", 1L)).thenReturn(false);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = dashboardService.create(command);

        assertThat(result.name()).isEqualTo("new-dash");
        verify(persistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameAlreadyExists() {
        var command = new ManageDashboardUseCase.CreateDashboardCommand(
                "existing-dash", "Existing", 1L, false, Collections.emptyList(), 1L);

        when(persistencePort.existsByNameAndClusterId("existing-dash", 1L)).thenReturn(true);

        assertThatThrownBy(() -> dashboardService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getById_shouldReturnDashboard_whenExists() {
        var dashboard = TestFixtures.aDashboard(1L, "dash");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(dashboard));

        var result = dashboardService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("dash");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dashboardService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getById_shouldThrowNotFound_whenDashboardIsDeleted() {
        var deleted = TestFixtures.aDeletedDashboard();
        when(persistencePort.findById(1L)).thenReturn(Optional.of(deleted));

        assertThatThrownBy(() -> dashboardService.getById(1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var dashboards = List.of(TestFixtures.aDashboard(1L, "dash1"));
        var pageResponse = new PageResponse<>(dashboards, 0, 20, 1L, 1, false, false);
        when(persistencePort.findAll(any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = dashboardService.list(pageRequest, 1L);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalItems()).isEqualTo(1L);
    }

    @Test
    void update_shouldUpdateFields() {
        var existing = TestFixtures.aDashboard(1L, "old-name");
        var command = new ManageDashboardUseCase.UpdateDashboardCommand(
                1L, "new-name", "New Description", true, null);

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = dashboardService.update(command);

        assertThat(result.name()).isEqualTo("new-name");
        assertThat(result.description()).isEqualTo("New Description");
        assertThat(result.isDefault()).isTrue();
    }

    @Test
    void update_shouldThrowNotFound_whenDashboardNotExists() {
        var command = new ManageDashboardUseCase.UpdateDashboardCommand(
                99L, "name", "desc", false, null);

        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dashboardService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_shouldSoftDelete_whenDashboardExists() {
        var dashboard = TestFixtures.aDashboard(1L, "dash");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(dashboard));

        dashboardService.delete(1L);

        verify(persistencePort).softDelete(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenDashboardNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dashboardService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
