package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.BindRoleUseCase.BindRoleCommand;
import com.kubemanager.auth.application.port.in.ManageRoleUseCase.CreateRoleCommand;
import com.kubemanager.auth.application.port.in.ManageRoleUseCase.UpdateRoleCommand;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.auth.support.TestFixtures;
import com.kubemanager.common.core.exception.KmException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService 단위 테스트")
class RoleServiceTest {

    @Mock private RolePersistencePort rolePersistence;
    @Mock private UserPersistencePort userPersistence;
    @Mock private AuthEventPort eventPort;

    private RoleService roleService;

    @BeforeEach
    void setUp() {
        roleService = new RoleService(rolePersistence, userPersistence, eventPort);
    }

    @Test
    @DisplayName("새 역할을 생성할 수 있다")
    void should_create_role_when_valid_command() {
        Role saved = TestFixtures.platformAdminRole();
        given(rolePersistence.existsByNameAndScope("PLATFORM_ADMIN", RoleScope.PLATFORM)).willReturn(false);
        given(rolePersistence.save(any())).willReturn(saved);

        Role result = roleService.create(new CreateRoleCommand(
                "PLATFORM_ADMIN", RoleScope.PLATFORM, "Platform Admin",
                "Admin role", List.of(TestFixtures.adminPermission())));

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("PLATFORM_ADMIN");
    }

    @Test
    @DisplayName("중복된 역할 이름으로 생성 시 예외가 발생한다")
    void should_throw_exception_when_role_name_duplicate() {
        given(rolePersistence.existsByNameAndScope("PLATFORM_ADMIN", RoleScope.PLATFORM)).willReturn(true);

        assertThatThrownBy(() -> roleService.create(new CreateRoleCommand(
                "PLATFORM_ADMIN", RoleScope.PLATFORM, "Dup", "Dup", List.of())))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("역할을 업데이트할 수 있다")
    void should_update_role_when_exists() {
        Role existing = TestFixtures.workspaceMemberRole();
        Role updated = new Role(existing.id(), existing.name(), existing.scope(),
                "Updated Display", "Updated desc", existing.permissions(),
                existing.builtIn(), existing.createdAt(), existing.updatedAt());
        given(rolePersistence.findById(3L)).willReturn(Optional.of(existing));
        given(rolePersistence.save(any())).willReturn(updated);

        Role result = roleService.update(3L, new UpdateRoleCommand("Updated Display", "Updated desc", null));

        assertThat(result.displayName()).isEqualTo("Updated Display");
    }

    @Test
    @DisplayName("빌트인 역할 삭제 시 예외가 발생한다")
    void should_throw_exception_when_deleting_builtin_role() {
        Role builtIn = TestFixtures.platformAdminRole();
        given(rolePersistence.findById(1L)).willReturn(Optional.of(builtIn));

        assertThatThrownBy(() -> roleService.delete(1L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("커스텀 역할을 삭제할 수 있다")
    void should_delete_role_when_not_builtin() {
        Role custom = new Role(10L, "CUSTOM", RoleScope.WORKSPACE, "Custom", "custom",
                List.of(), false, java.time.Instant.now(), java.time.Instant.now());
        given(rolePersistence.findById(10L)).willReturn(Optional.of(custom));

        roleService.delete(10L);

        then(rolePersistence).should().deleteById(10L);
    }

    @Test
    @DisplayName("ID로 역할을 조회할 수 있다")
    void should_return_role_when_found_by_id() {
        Role role = TestFixtures.clusterAdminRole();
        given(rolePersistence.findById(2L)).willReturn(Optional.of(role));

        Role result = roleService.getById(2L);

        assertThat(result.name()).isEqualTo("CLUSTER_ADMIN");
    }

    @Test
    @DisplayName("존재하지 않는 역할 조회 시 예외가 발생한다")
    void should_throw_exception_when_role_not_found() {
        given(rolePersistence.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> roleService.getById(999L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("사용자에게 역할을 바인딩할 수 있다")
    void should_bind_role_when_user_and_role_exist() {
        given(userPersistence.findById(1L)).willReturn(Optional.of(TestFixtures.defaultUser()));
        given(rolePersistence.findById(1L)).willReturn(Optional.of(TestFixtures.platformAdminRole()));
        given(rolePersistence.saveBinding(any())).willReturn(TestFixtures.defaultRoleBinding());

        RoleBinding result = roleService.bind(new BindRoleCommand(1L, 1L, RoleScope.PLATFORM, null));

        assertThat(result).isNotNull();
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("역할 바인딩 해제 시 이벤트가 발행된다")
    void should_publish_event_when_unbind() {
        given(rolePersistence.findBindingById(1L)).willReturn(Optional.of(TestFixtures.defaultRoleBinding()));

        roleService.unbind(1L);

        then(rolePersistence).should().deleteBindingById(1L);
        then(eventPort).should().publish(any());
    }
}
