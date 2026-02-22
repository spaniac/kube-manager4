package com.kubemanager.common.security.jwt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JwtClaims 단위 테스트")
class JwtClaimsTest {

    @Test
    @DisplayName("JwtClaims 레코드를 생성하고 필드에 접근할 수 있다")
    void should_create_and_access_fields_when_constructed() {
        List<String> roles = List.of("PLATFORM_ADMIN", "CLUSTER_ADMIN");
        JwtClaims claims = new JwtClaims("user-1", "testuser", roles);

        assertThat(claims.userId()).isEqualTo("user-1");
        assertThat(claims.username()).isEqualTo("testuser");
        assertThat(claims.roles()).containsExactlyInAnyOrder("PLATFORM_ADMIN", "CLUSTER_ADMIN");
    }

    @Test
    @DisplayName("동일한 값으로 생성된 JwtClaims는 동등하다")
    void should_be_equal_when_same_values() {
        JwtClaims claims1 = new JwtClaims("user-1", "testuser", List.of("ROLE_A"));
        JwtClaims claims2 = new JwtClaims("user-1", "testuser", List.of("ROLE_A"));

        assertThat(claims1).isEqualTo(claims2);
    }

    @Test
    @DisplayName("빈 역할 목록으로 JwtClaims를 생성할 수 있다")
    void should_create_with_empty_roles_when_no_roles() {
        JwtClaims claims = new JwtClaims("user-2", "emptyuser", List.of());

        assertThat(claims.roles()).isEmpty();
    }

    @Test
    @DisplayName("JwtClaims 레코드의 toString은 필드 값을 포함한다")
    void should_include_fields_in_tostring() {
        JwtClaims claims = new JwtClaims("user-3", "bob", List.of("WORKSPACE_MEMBER"));

        String str = claims.toString();

        assertThat(str).contains("user-3");
        assertThat(str).contains("bob");
    }
}
