package com.kubemanager.workspace.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.workspace.application.port.in.CreateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.UpdateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.out.WorkspaceEventPort;
import com.kubemanager.workspace.application.port.out.WorkspacePersistencePort;
import com.kubemanager.workspace.application.service.WorkspaceService;
import com.kubemanager.workspace.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkspaceServiceTest {

    @Mock
    private WorkspacePersistencePort persistencePort;

    @Mock
    private WorkspaceEventPort eventPort;

    @InjectMocks
    private WorkspaceService workspaceService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new CreateWorkspaceUseCase.CreateWorkspaceCommand(
                "new-ws", "New WS", "desc", 1L);
        var saved = TestFixtures.aWorkspace(1L, "new-ws");

        when(persistencePort.existsByName("new-ws")).thenReturn(false);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = workspaceService.create(command);

        assertThat(result.name()).isEqualTo("new-ws");
        verify(eventPort).publish(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameAlreadyExists() {
        var command = new CreateWorkspaceUseCase.CreateWorkspaceCommand(
                "existing-ws", null, null, 1L);

        when(persistencePort.existsByName("existing-ws")).thenReturn(true);

        assertThatThrownBy(() -> workspaceService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getById_shouldReturnWorkspace_whenExists() {
        var workspace = TestFixtures.aWorkspace(1L, "ws");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(workspace));

        var result = workspaceService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> workspaceService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_shouldUpdateDisplayNameAndDescription() {
        var existing = TestFixtures.aWorkspace(1L, "ws");
        var command = new UpdateWorkspaceUseCase.UpdateWorkspaceCommand(1L, "New Display", "New Desc");

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = workspaceService.update(command);

        assertThat(result.displayName()).isEqualTo("New Display");
        assertThat(result.description()).isEqualTo("New Desc");
    }

    @Test
    void delete_shouldSoftDelete_whenWorkspaceExists() {
        var workspace = TestFixtures.aWorkspace(1L, "ws");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(workspace));

        workspaceService.delete(1L);

        verify(persistencePort).softDelete(1L);
    }
}
