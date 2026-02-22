package com.kubemanager.common.security.rbac;

import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.security.context.SecurityContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleCheckAspect 단위 테스트")
class RoleCheckAspectTest {

    private RoleCheckAspect aspect;

    @Mock
    private RequireRole requireRole;

    @BeforeEach
    void setUp() {
        aspect = new RoleCheckAspect();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clear();
    }

    @Test
    @DisplayName("SecurityContext에 컨텍스트가 없으면 UNAUTHORIZED 예외가 발생한다")
    void should_throw_unauthorized_when_no_security_context() {
        assertThatThrownBy(() -> aspect.checkRole(requireRole))
                .isInstanceOf(KmException.class)
                .hasMessageContaining("인증");
    }

    @Test
    @DisplayName("필요한 역할을 가진 사용자는 접근이 허용된다")
    void should_allow_access_when_user_has_required_role() {
        SecurityContextHolder.set(new SecurityContextHolder.UserPrincipal(
                "user-1", "admin", List.of("PLATFORM_ADMIN")
        ));
        given(requireRole.value()).willReturn(new PlatformRole[]{PlatformRole.PLATFORM_ADMIN});

        assertThatCode(() -> aspect.checkRole(requireRole)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("필요한 역할이 없는 사용자는 FORBIDDEN 예외가 발생한다")
    void should_throw_forbidden_when_user_lacks_required_role() {
        SecurityContextHolder.set(new SecurityContextHolder.UserPrincipal(
                "user-2", "member", List.of("WORKSPACE_MEMBER")
        ));
        given(requireRole.value()).willReturn(new PlatformRole[]{PlatformRole.PLATFORM_ADMIN});

        assertThatThrownBy(() -> aspect.checkRole(requireRole))
                .isInstanceOf(KmException.class)
                .hasMessageContaining("권한");
    }

    @Test
    @DisplayName("여러 허용 역할 중 하나를 가진 사용자는 접근이 허용된다")
    void should_allow_access_when_user_has_one_of_required_roles() {
        SecurityContextHolder.set(new SecurityContextHolder.UserPrincipal(
                "user-3", "clusteradmin", List.of("CLUSTER_ADMIN")
        ));
        given(requireRole.value()).willReturn(
                new PlatformRole[]{PlatformRole.PLATFORM_ADMIN, PlatformRole.CLUSTER_ADMIN}
        );

        assertThatCode(() -> aspect.checkRole(requireRole)).doesNotThrowAnyException();
    }
}
