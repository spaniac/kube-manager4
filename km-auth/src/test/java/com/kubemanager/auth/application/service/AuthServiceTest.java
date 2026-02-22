package com.kubemanager.auth.application.service;

import com.kubemanager.auth.application.port.in.LoginUseCase.LoginCommand;
import com.kubemanager.auth.application.port.in.LoginUseCase.LoginResult;
import com.kubemanager.auth.application.port.in.RefreshTokenUseCase;
import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.auth.application.port.out.RolePersistencePort;
import com.kubemanager.auth.application.port.out.SessionPersistencePort;
import com.kubemanager.auth.application.port.out.TokenStorePort;
import com.kubemanager.auth.application.port.out.UserPersistencePort;
import com.kubemanager.auth.domain.model.RoleBinding;
import com.kubemanager.auth.domain.model.RoleScope;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.auth.support.TestFixtures;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.security.jwt.JwtClaims;
import com.kubemanager.common.security.jwt.JwtProperties;
import com.kubemanager.common.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 단위 테스트")
class AuthServiceTest {

    @Mock private UserPersistencePort userPersistence;
    @Mock private RolePersistencePort rolePersistence;
    @Mock private SessionPersistencePort sessionPersistence;
    @Mock private TokenStorePort tokenStore;
    @Mock private AuthEventPort eventPort;
    @Mock private PasswordEncoder passwordEncoder;

    private AuthService authService;
    private JwtTokenProvider jwtTokenProvider;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "test-secret-key-for-auth-service-tests-32ch".getBytes());
        jwtProperties = new JwtProperties(secret, 3600L, 604800L);
        jwtTokenProvider = new JwtTokenProvider(jwtProperties);
        authService = new AuthService(userPersistence, rolePersistence, sessionPersistence,
                tokenStore, eventPort, jwtTokenProvider, jwtProperties, passwordEncoder);
    }

    @Test
    @DisplayName("올바른 자격증명으로 로그인하면 토큰이 반환된다")
    void should_return_tokens_when_valid_credentials() {
        User user = TestFixtures.activeUser();
        given(userPersistence.findByUsername("activeuser")).willReturn(Optional.of(user));
        given(passwordEncoder.matches("password123", user.passwordHash())).willReturn(true);
        given(userPersistence.save(any())).willReturn(user);
        given(rolePersistence.findBindingsByUserId(user.id())).willReturn(List.of());

        LoginResult result = authService.login(
                new LoginCommand("activeuser", "password123", "127.0.0.1", "TestAgent"));

        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isNotBlank();
        assertThat(result.refreshToken()).isNotBlank();
        assertThat(result.user().username()).isEqualTo("activeuser");
        then(sessionPersistence).should().saveSession(anyLong(), anyString(), anyString(), anyString(), any(Instant.class));
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("존재하지 않는 사용자로 로그인하면 예외가 발생한다")
    void should_throw_exception_when_user_not_found() {
        given(userPersistence.findByUsername("unknown")).willReturn(Optional.empty());

        assertThatThrownBy(() ->
                authService.login(new LoginCommand("unknown", "pass", "127.0.0.1", "Agent")))
                .isInstanceOf(KmException.class);
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("잠긴 계정으로 로그인하면 ACCOUNT_LOCKED 예외가 발생한다")
    void should_throw_account_locked_when_locked_user() {
        User locked = TestFixtures.lockedUser();
        given(userPersistence.findByUsername("lockeduser")).willReturn(Optional.of(locked));

        assertThatThrownBy(() ->
                authService.login(new LoginCommand("lockeduser", "pass", "127.0.0.1", "Agent")))
                .isInstanceOf(KmException.class)
                .hasMessageContaining("잠겼");
    }

    @Test
    @DisplayName("비활성 계정으로 로그인하면 ACCOUNT_DISABLED 예외가 발생한다")
    void should_throw_account_disabled_when_inactive_user() {
        User inactive = TestFixtures.inactiveUser();
        given(userPersistence.findByUsername("inactiveuser")).willReturn(Optional.of(inactive));

        assertThatThrownBy(() ->
                authService.login(new LoginCommand("inactiveuser", "pass", "127.0.0.1", "Agent")))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("잘못된 비밀번호로 로그인하면 실패 카운트가 증가한다")
    void should_increment_failed_count_when_wrong_password() {
        User user = TestFixtures.activeUser();
        given(userPersistence.findByUsername("activeuser")).willReturn(Optional.of(user));
        given(passwordEncoder.matches("wrongpass", user.passwordHash())).willReturn(false);
        given(userPersistence.save(any())).willReturn(user.withFailedLogin());

        assertThatThrownBy(() ->
                authService.login(new LoginCommand("activeuser", "wrongpass", "127.0.0.1", "Agent")))
                .isInstanceOf(KmException.class);
        then(userPersistence).should().save(any());
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("로그아웃 시 리프레시 토큰 세션이 취소된다")
    void should_revoke_session_when_logout() {
        authService.logout("access-token", "refresh-token");

        then(sessionPersistence).should().revokeByRefreshTokenHash(anyString());
        then(tokenStore).should().blacklistAccessToken(anyString(), anyLong());
    }

    @Test
    @DisplayName("로그아웃 시 토큰이 null이면 블랙리스트에 추가하지 않는다")
    void should_not_blacklist_when_null_tokens() {
        authService.logout(null, null);

        then(sessionPersistence).should(never()).revokeByRefreshTokenHash(anyString());
        then(tokenStore).should(never()).blacklistAccessToken(anyString(), anyLong());
    }
}
