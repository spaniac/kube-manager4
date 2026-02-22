package com.kubemanager.auth.domain.model;

import com.kubemanager.auth.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("User 도메인 모델 단위 테스트")
class UserTest {

    @Test
    @DisplayName("ACTIVE 상태이고 deletedAt이 null이면 isActive()가 true를 반환한다")
    void should_return_true_when_active_and_not_deleted() {
        User user = TestFixtures.activeUser();

        assertThat(user.isActive()).isTrue();
    }

    @Test
    @DisplayName("INACTIVE 상태이면 isActive()가 false를 반환한다")
    void should_return_false_when_inactive() {
        User user = TestFixtures.inactiveUser();

        assertThat(user.isActive()).isFalse();
    }

    @Test
    @DisplayName("LOCKED 상태이면 isLocked()가 true를 반환한다")
    void should_return_true_when_status_locked() {
        User user = TestFixtures.lockedUser();

        assertThat(user.isLocked()).isTrue();
    }

    @Test
    @DisplayName("lockedUntil이 미래이면 isLocked()가 true를 반환한다")
    void should_return_true_when_locked_until_in_future() {
        User user = new User(
                1L, "user", "e@e.com", "hash", "Name", null,
                UserStatus.ACTIVE, null, null, 0,
                Instant.now().plusSeconds(3600), // lockedUntil in future
                Instant.now(), Instant.now(), null);

        assertThat(user.isLocked()).isTrue();
    }

    @Test
    @DisplayName("lockedUntil이 과거이면 isLocked()가 false를 반환한다")
    void should_return_false_when_locked_until_in_past() {
        User user = new User(
                1L, "user", "e@e.com", "hash", "Name", null,
                UserStatus.ACTIVE, null, null, 0,
                Instant.now().minusSeconds(3600), // lockedUntil in past
                Instant.now(), Instant.now(), null);

        assertThat(user.isLocked()).isFalse();
    }

    @Test
    @DisplayName("withFailedLogin()이 호출될 때마다 failedLoginCount가 증가한다")
    void should_increment_failed_count_when_with_failed_login() {
        User user = TestFixtures.activeUser();

        User updated = user.withFailedLogin();

        assertThat(updated.failedLoginCount()).isEqualTo(user.failedLoginCount() + 1);
    }

    @Test
    @DisplayName("failedLoginCount가 5에 도달하면 LOCKED 상태가 된다")
    void should_become_locked_when_failed_count_reaches_five() {
        User user = new User(
                1L, "user", "e@e.com", "hash", "Name", null,
                UserStatus.ACTIVE, null, null, 4, null,
                Instant.now(), Instant.now(), null);

        User locked = user.withFailedLogin();

        assertThat(locked.status()).isEqualTo(UserStatus.LOCKED);
        assertThat(locked.failedLoginCount()).isEqualTo(5);
        assertThat(locked.lockedUntil()).isNotNull();
    }

    @Test
    @DisplayName("withLoginSuccess() 호출 시 failedLoginCount가 0으로 초기화된다")
    void should_reset_failed_count_when_login_success() {
        User user = new User(
                1L, "user", "e@e.com", "hash", "Name", null,
                UserStatus.ACTIVE, null, null, 3, null,
                Instant.now(), Instant.now(), null);

        User success = user.withLoginSuccess();

        assertThat(success.failedLoginCount()).isEqualTo(0);
        assertThat(success.lockedUntil()).isNull();
        assertThat(success.lastLoginAt()).isNotNull();
    }

    @Test
    @DisplayName("deletedAt이 설정된 경우 isActive()가 false를 반환한다")
    void should_return_false_when_deleted() {
        User user = new User(
                1L, "user", "e@e.com", "hash", "Name", null,
                UserStatus.ACTIVE, null, null, 0, null,
                Instant.now(), Instant.now(), Instant.now()); // deletedAt set

        assertThat(user.isActive()).isFalse();
    }
}
