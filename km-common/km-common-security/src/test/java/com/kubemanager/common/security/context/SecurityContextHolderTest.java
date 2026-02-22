package com.kubemanager.common.security.context;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SecurityContextHolder 단위 테스트")
class SecurityContextHolderTest {

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clear();
    }

    @Test
    @DisplayName("UserPrincipal을 설정하고 조회할 수 있다")
    void should_return_principal_when_set() {
        SecurityContextHolder.UserPrincipal principal =
                new SecurityContextHolder.UserPrincipal("user-1", "alice", List.of("PLATFORM_ADMIN"));

        SecurityContextHolder.set(principal);

        SecurityContextHolder.UserPrincipal result = SecurityContextHolder.current();
        assertThat(result).isNotNull();
        assertThat(result.userId()).isEqualTo("user-1");
        assertThat(result.username()).isEqualTo("alice");
        assertThat(result.roles()).containsExactly("PLATFORM_ADMIN");
    }

    @Test
    @DisplayName("컨텍스트를 클리어하면 null을 반환한다")
    void should_return_null_when_context_cleared() {
        SecurityContextHolder.set(
                new SecurityContextHolder.UserPrincipal("user-1", "alice", List.of())
        );

        SecurityContextHolder.clear();

        assertThat(SecurityContextHolder.current()).isNull();
    }

    @Test
    @DisplayName("설정 전 조회 시 null을 반환한다")
    void should_return_null_when_not_set() {
        assertThat(SecurityContextHolder.current()).isNull();
    }

    @Test
    @DisplayName("UserPrincipal의 roles 목록에 접근할 수 있다")
    void should_access_roles_from_principal() {
        List<String> roles = List.of("CLUSTER_ADMIN", "WORKSPACE_MEMBER");
        SecurityContextHolder.set(
                new SecurityContextHolder.UserPrincipal("user-2", "bob", roles)
        );

        SecurityContextHolder.UserPrincipal result = SecurityContextHolder.current();

        assertThat(result.roles()).containsExactlyInAnyOrder("CLUSTER_ADMIN", "WORKSPACE_MEMBER");
    }
}
