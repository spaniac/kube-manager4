package com.kubemanager.common.web.context;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserContext 단위 테스트")
class UserContextTest {

    @Test
    @DisplayName("UserContext 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_and_access_fields_when_constructed() {
        UserContext ctx = new UserContext("user-1", "alice", List.of("PLATFORM_ADMIN"));

        assertThat(ctx.userId()).isEqualTo("user-1");
        assertThat(ctx.username()).isEqualTo("alice");
        assertThat(ctx.roles()).containsExactly("PLATFORM_ADMIN");
    }

    @Test
    @DisplayName("run() 블록 내에서 current()로 현재 컨텍스트를 조회할 수 있다")
    void should_return_context_when_inside_run_block() {
        UserContext ctx = new UserContext("user-2", "bob", List.of("CLUSTER_ADMIN"));
        AtomicReference<UserContext> captured = new AtomicReference<>();

        UserContext.run(ctx, () -> captured.set(UserContext.current()));

        assertThat(captured.get()).isNotNull();
        assertThat(captured.get().userId()).isEqualTo("user-2");
        assertThat(captured.get().username()).isEqualTo("bob");
    }

    @Test
    @DisplayName("hasRole()이 역할 포함 여부를 올바르게 반환한다")
    void should_return_true_when_user_has_role() {
        UserContext ctx = new UserContext("user-3", "charlie", List.of("WORKSPACE_MEMBER", "CLUSTER_ADMIN"));

        assertThat(ctx.hasRole("WORKSPACE_MEMBER")).isTrue();
        assertThat(ctx.hasRole("PLATFORM_ADMIN")).isFalse();
    }

    @Test
    @DisplayName("isPlatformAdmin()이 PLATFORM_ADMIN 역할 여부를 반환한다")
    void should_return_true_when_is_platform_admin() {
        UserContext adminCtx = new UserContext("admin-1", "admin", List.of("PLATFORM_ADMIN"));
        UserContext memberCtx = new UserContext("member-1", "member", List.of("WORKSPACE_MEMBER"));

        assertThat(adminCtx.isPlatformAdmin()).isTrue();
        assertThat(memberCtx.isPlatformAdmin()).isFalse();
    }

    @Test
    @DisplayName("역할 목록이 null이면 hasRole()이 false를 반환한다")
    void should_return_false_when_roles_null() {
        UserContext ctx = new UserContext("user-4", "dave", null);

        assertThat(ctx.hasRole("PLATFORM_ADMIN")).isFalse();
    }
}
