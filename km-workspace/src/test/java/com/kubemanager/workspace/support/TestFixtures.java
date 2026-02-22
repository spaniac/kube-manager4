package com.kubemanager.workspace.support;

import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;
import com.kubemanager.workspace.domain.model.WorkspaceStatus;

import java.time.Instant;

public class TestFixtures {

    public static Workspace aWorkspace() {
        return new Workspace(
                1L,
                "test-workspace",
                "Test Workspace",
                "A test workspace",
                1L,
                WorkspaceStatus.ACTIVE,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static Workspace aWorkspace(Long id, String name) {
        return new Workspace(
                id,
                name,
                name + " Display",
                "Description for " + name,
                1L,
                WorkspaceStatus.ACTIVE,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static WorkspaceMember aWorkspaceMember() {
        return new WorkspaceMember(1L, 1L, 2L, 1L, Instant.now());
    }

    public static WorkspaceMember aWorkspaceMember(Long workspaceId, Long userId) {
        return new WorkspaceMember(null, workspaceId, userId, 1L, Instant.now());
    }

    public static NamespaceBinding aNamespaceBinding() {
        return new NamespaceBinding(1L, 1L, 1L, "default", true, Instant.now());
    }

    public static NamespaceBinding aNamespaceBinding(Long workspaceId, Long clusterId, String namespace) {
        return new NamespaceBinding(null, workspaceId, clusterId, namespace, true, Instant.now());
    }

    public static WorkspaceQuota aWorkspaceQuota() {
        return new WorkspaceQuota(1L, 1L, "4", "8Gi", 100, 5, "100Gi", Instant.now(), Instant.now());
    }

    public static WorkspaceQuota aWorkspaceQuota(Long workspaceId) {
        return new WorkspaceQuota(null, workspaceId, "4", "8Gi", 100, 5, "100Gi", Instant.now(), Instant.now());
    }
}
