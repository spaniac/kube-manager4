package com.kubemanager.workspace.domain;

import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceStatus;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class WorkspaceTest {

    @Test
    void isDeleted_returnsFalse_whenDeletedAtIsNull() {
        var workspace = new Workspace(1L, "ws", "WS", null, 1L,
                WorkspaceStatus.ACTIVE, Instant.now(), Instant.now(), null);
        assertThat(workspace.isDeleted()).isFalse();
    }

    @Test
    void isDeleted_returnsTrue_whenDeletedAtIsSet() {
        var workspace = new Workspace(1L, "ws", "WS", null, 1L,
                WorkspaceStatus.ACTIVE, Instant.now(), Instant.now(), Instant.now());
        assertThat(workspace.isDeleted()).isTrue();
    }

    @Test
    void isActive_returnsTrue_whenStatusActiveAndNotDeleted() {
        var workspace = new Workspace(1L, "ws", "WS", null, 1L,
                WorkspaceStatus.ACTIVE, Instant.now(), Instant.now(), null);
        assertThat(workspace.isActive()).isTrue();
    }

    @Test
    void isActive_returnsFalse_whenStatusInactive() {
        var workspace = new Workspace(1L, "ws", "WS", null, 1L,
                WorkspaceStatus.INACTIVE, Instant.now(), Instant.now(), null);
        assertThat(workspace.isActive()).isFalse();
    }

    @Test
    void isActive_returnsFalse_whenDeleted() {
        var workspace = new Workspace(1L, "ws", "WS", null, 1L,
                WorkspaceStatus.ACTIVE, Instant.now(), Instant.now(), Instant.now());
        assertThat(workspace.isActive()).isFalse();
    }
}
