package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.CreateUserUseCase.CreateUserCommand;
import com.kubemanager.auth.application.port.in.UpdateUserUseCase;
import com.kubemanager.auth.application.port.in.ChangePasswordUseCase;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.auth.support.TestFixtures;
import com.kubemanager.common.core.exception.KmException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService 단위 테스트")
class UserServiceTest {

    @Mock private UserPersistencePort userPersistence;
    @Mock private RolePersistencePort rolePersistence;
    @Mock private AuthEventPort eventPort;
    @Mock private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userPersistence, rolePersistence, eventPort, passwordEncoder);
    }

    @Test
    @DisplayName("새 사용자를 생성할 수 있다")
    void should_create_user_when_valid_command() {
        User saved = TestFixtures.activeUser();
        given(userPersistence.existsByUsername("newuser")).willReturn(false);
        given(userPersistence.existsByEmail("new@example.com")).willReturn(false);
        given(passwordEncoder.encode(anyString())).willReturn("$2a$10$hashed");
        given(userPersistence.save(any())).willReturn(saved);

        User result = userService.create(new CreateUserCommand(
                "newuser", "new@example.com", "password123", "New User", null));

        assertThat(result).isNotNull();
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("중복된 사용자명으로 생성 시 예외가 발생한다")
    void should_throw_exception_when_username_duplicate() {
        given(userPersistence.existsByUsername("activeuser")).willReturn(true);

        assertThatThrownBy(() -> userService.create(
                new CreateUserCommand("activeuser", "new@example.com", "pass", "Name", null)))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("중복된 이메일로 생성 시 예외가 발생한다")
    void should_throw_exception_when_email_duplicate() {
        given(userPersistence.existsByUsername("newuser")).willReturn(false);
        given(userPersistence.existsByEmail("dup@example.com")).willReturn(true);

        assertThatThrownBy(() -> userService.create(
                new CreateUserCommand("newuser", "dup@example.com", "pass", "Name", null)))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("ID로 사용자를 조회할 수 있다")
    void should_return_user_when_found_by_id() {
        User user = TestFixtures.defaultUser();
        given(userPersistence.findById(1L)).willReturn(Optional.of(user));

        User result = userService.getById(1L);

        assertThat(result).isEqualTo(user);
    }

    @Test
    @DisplayName("존재하지 않는 ID로 조회 시 예외가 발생한다")
    void should_throw_exception_when_user_not_found_by_id() {
        given(userPersistence.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(999L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("사용자명으로 사용자를 조회할 수 있다")
    void should_return_user_when_found_by_username() {
        User user = TestFixtures.defaultUser();
        given(userPersistence.findByUsername("testuser")).willReturn(Optional.of(user));

        User result = userService.getByUsername("testuser");

        assertThat(result.username()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("사용자 권한 목록을 반환할 수 있다")
    void should_return_permissions_when_user_has_roles() {
        User user = TestFixtures.defaultUser();
        given(userPersistence.findById(1L)).willReturn(Optional.of(user));
        given(rolePersistence.findBindingsByUserId(1L)).willReturn(
                List.of(TestFixtures.defaultRoleBinding()));
        given(rolePersistence.findById(1L)).willReturn(
                Optional.of(TestFixtures.platformAdminRole()));

        List<Permission> permissions = userService.getPermissions(1L);

        assertThat(permissions).isNotEmpty();
    }

    @Test
    @DisplayName("현재 비밀번호가 맞으면 비밀번호를 변경할 수 있다")
    void should_change_password_when_current_password_correct() {
        User user = TestFixtures.activeUser();
        given(userPersistence.findById(2L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("oldpass", user.passwordHash())).willReturn(true);
        given(passwordEncoder.encode("newPassword1")).willReturn("$2a$10$newhash");
        given(userPersistence.save(any())).willReturn(user);

        userService.changePassword(new ChangePasswordUseCase.ChangePasswordCommand(2L, "oldpass", "newPassword1"));

        then(userPersistence).should().save(any());
    }

    @Test
    @DisplayName("현재 비밀번호가 틀리면 예외가 발생한다")
    void should_throw_exception_when_current_password_wrong() {
        User user = TestFixtures.activeUser();
        given(userPersistence.findById(2L)).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrongpass", user.passwordHash())).willReturn(false);

        assertThatThrownBy(() -> userService.changePassword(
                new ChangePasswordUseCase.ChangePasswordCommand(2L, "wrongpass", "newPassword1")))
                .isInstanceOf(KmException.class);
    }
}
