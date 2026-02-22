package com.kubemanager.auth.support;

import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;

import java.time.Instant;
import java.util.List;

public final class TestFixtures {

    private TestFixtures() {}

    public static User defaultUser() {
        return new User(
                1L, "testuser", "test@example.com", "$2a$10$hashedpassword",
                "Test User", null, UserStatus.ACTIVE,
                Instant.now().minusSeconds(3600), Instant.now().minusSeconds(86400),
                0, null, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600), null
        );
    }

    public static User activeUser() {
        return new User(
                2L, "activeuser", "active@example.com", "$2a$10$hashedpassword",
                "Active User", null, UserStatus.ACTIVE,
                Instant.now().minusSeconds(600), Instant.now().minusSeconds(86400),
                0, null, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(600), null
        );
    }

    public static User lockedUser() {
        return new User(
                3L, "lockeduser", "locked@example.com", "$2a$10$hashedpassword",
                "Locked User", null, UserStatus.LOCKED,
                null, Instant.now().minusSeconds(86400),
                5, Instant.now().plusSeconds(1800),
                Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600), null
        );
    }

    public static User inactiveUser() {
        return new User(
                4L, "inactiveuser", "inactive@example.com", "$2a$10$hashedpassword",
                "Inactive User", null, UserStatus.INACTIVE,
                null, Instant.now().minusSeconds(86400),
                0, null, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600), null
        );
    }

    public static Role platformAdminRole() {
        return new Role(
                1L, "PLATFORM_ADMIN", RoleScope.PLATFORM, "Platform Admin",
                "Full platform administrator", List.of(adminPermission()),
                true, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(86400)
        );
    }

    public static Role clusterAdminRole() {
        return new Role(
                2L, "CLUSTER_ADMIN", RoleScope.CLUSTER, "Cluster Admin",
                "Cluster administrator", List.of(defaultPermission()),
                true, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(86400)
        );
    }

    public static Role workspaceMemberRole() {
        return new Role(
                3L, "WORKSPACE_MEMBER", RoleScope.WORKSPACE, "Workspace Member",
                "Workspace member", List.of(defaultPermission()),
                true, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(86400)
        );
    }

    public static Permission defaultPermission() {
        return new Permission("cluster", List.of("read", "list"));
    }

    public static Permission adminPermission() {
        return new Permission("*", List.of("*"));
    }

    public static RoleBinding defaultRoleBinding() {
        return new RoleBinding(
                1L, 1L, 1L, RoleScope.PLATFORM, null, Instant.now().minusSeconds(3600)
        );
    }
}
