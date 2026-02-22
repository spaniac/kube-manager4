package com.kubemanager.auth.domain.model;

import com.kubemanager.auth.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Role 도메인 모델 단위 테스트")
class RoleTest {

    @Test
    @DisplayName("Role 레코드를 생성하고 기본 필드에 접근할 수 있다")
    void should_create_role_and_access_fields() {
        Role role = TestFixtures.platformAdminRole();

        assertThat(role.id()).isEqualTo(1L);
        assertThat(role.name()).isEqualTo("PLATFORM_ADMIN");
        assertThat(role.scope()).isEqualTo(RoleScope.PLATFORM);
        assertThat(role.displayName()).isEqualTo("Platform Admin");
        assertThat(role.builtIn()).isTrue();
        assertThat(role.createdAt()).isNotNull();
        assertThat(role.updatedAt()).isNotNull();
    }

    @Test
    @DisplayName("내장 역할(builtIn=true)은 builtIn 필드가 true이다")
    void should_have_builtin_true_for_built_in_role() {
        Role builtIn = TestFixtures.clusterAdminRole();

        assertThat(builtIn.builtIn()).isTrue();
    }

    @Test
    @DisplayName("커스텀 역할(builtIn=false)은 builtIn 필드가 false이다")
    void should_have_builtin_false_for_custom_role() {
        Role custom = new Role(
                10L, "CUSTOM_ROLE", RoleScope.WORKSPACE,
                "Custom Role", "A custom role",
                List.of(TestFixtures.defaultPermission()),
                false, Instant.now(), Instant.now()
        );

        assertThat(custom.builtIn()).isFalse();
    }

    @Test
    @DisplayName("Role의 permissions 목록에 접근할 수 있다")
    void should_access_permissions_list() {
        Role role = TestFixtures.platformAdminRole();

        assertThat(role.permissions()).isNotNull();
        assertThat(role.permissions()).isNotEmpty();
        assertThat(role.permissions().get(0).resource()).isEqualTo("*");
    }

    @Test
    @DisplayName("CLUSTER 범위 역할을 생성할 수 있다")
    void should_create_cluster_scoped_role() {
        Role role = TestFixtures.clusterAdminRole();

        assertThat(role.scope()).isEqualTo(RoleScope.CLUSTER);
        assertThat(role.name()).isEqualTo("CLUSTER_ADMIN");
    }

    @Test
    @DisplayName("WORKSPACE 범위 역할을 생성할 수 있다")
    void should_create_workspace_scoped_role() {
        Role role = TestFixtures.workspaceMemberRole();

        assertThat(role.scope()).isEqualTo(RoleScope.WORKSPACE);
        assertThat(role.name()).isEqualTo("WORKSPACE_MEMBER");
    }

    @Test
    @DisplayName("Permission 레코드는 resource와 actions 필드를 가진다")
    void should_access_permission_fields() {
        Permission perm = TestFixtures.adminPermission();

        assertThat(perm.resource()).isEqualTo("*");
        assertThat(perm.actions()).containsExactly("*");
    }

    @Test
    @DisplayName("빈 permissions 목록을 가진 역할을 생성할 수 있다")
    void should_create_role_with_empty_permissions() {
        Role role = new Role(
                99L, "EMPTY_ROLE", RoleScope.PLATFORM,
                "Empty", "No permissions",
                List.of(), false, Instant.now(), Instant.now()
        );

        assertThat(role.permissions()).isEmpty();
    }
}
