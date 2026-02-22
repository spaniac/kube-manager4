package com.kubemanager.auth.domain.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Auth 도메인 이벤트 단위 테스트")
class AuthEventsTest {

    @Test
    @DisplayName("UserLoggedIn 이벤트를 생성할 수 있다")
    void should_create_user_logged_in_event() {
        UserLoggedIn event = new UserLoggedIn(1L, "testuser", "127.0.0.1");

        assertThat(event.getUserId()).isEqualTo(1L);
        assertThat(event.getUsername()).isEqualTo("testuser");
        assertThat(event.getIpAddress()).isEqualTo("127.0.0.1");
        assertThat(event.getEventId()).isNotNull();
        assertThatCode(() -> UUID.fromString(event.getEventId())).doesNotThrowAnyException();
        assertThat(event.getOccurredAt()).isNotNull();
        assertThat(event.getEventType()).isEqualTo("USER_LOGGED_IN");
    }

    @Test
    @DisplayName("LoginFailed 이벤트를 생성할 수 있다")
    void should_create_login_failed_event() {
        LoginFailed event = new LoginFailed("testuser", "10.0.0.1", "INVALID_PASSWORD");

        assertThat(event.getUsername()).isEqualTo("testuser");
        assertThat(event.getIpAddress()).isEqualTo("10.0.0.1");
        assertThat(event.getReason()).isEqualTo("INVALID_PASSWORD");
        assertThat(event.getEventType()).isEqualTo("LOGIN_FAILED");
        assertThat(event.getEventId()).isNotNull();
    }

    @Test
    @DisplayName("UserCreated 이벤트를 생성할 수 있다")
    void should_create_user_created_event() {
        UserCreated event = new UserCreated(42L, "newuser");

        assertThat(event.getUserId()).isEqualTo(42L);
        assertThat(event.getUsername()).isEqualTo("newuser");
        assertThat(event.getEventType()).isEqualTo("USER_CREATED");
    }

    @Test
    @DisplayName("UserUpdated 이벤트를 생성할 수 있다")
    void should_create_user_updated_event() {
        UserUpdated event = new UserUpdated(42L, "updateduser");

        assertThat(event.getUserId()).isEqualTo(42L);
        assertThat(event.getUsername()).isEqualTo("updateduser");
        assertThat(event.getEventType()).isEqualTo("USER_UPDATED");
    }

    @Test
    @DisplayName("RoleBindingChanged 이벤트를 생성할 수 있다")
    void should_create_role_binding_changed_event() {
        RoleBindingChanged event = new RoleBindingChanged(1L, 2L, "BOUND");

        assertThat(event.getUserId()).isEqualTo(1L);
        assertThat(event.getRoleId()).isEqualTo(2L);
        assertThat(event.getAction()).isEqualTo("BOUND");
        assertThat(event.getEventType()).isEqualTo("ROLE_BINDING_CHANGED");
    }

    @Test
    @DisplayName("각 이벤트는 고유한 eventId를 가진다")
    void should_have_unique_event_ids() {
        UserLoggedIn event1 = new UserLoggedIn(1L, "user", "127.0.0.1");
        UserLoggedIn event2 = new UserLoggedIn(1L, "user", "127.0.0.1");

        assertThat(event1.getEventId()).isNotEqualTo(event2.getEventId());
    }
}
