package com.kubemanager.auth.adapter.out.persistence;

import com.kubemanager.auth.adapter.out.persistence.adapter.SessionPersistenceAdapter;
import com.kubemanager.auth.adapter.out.persistence.entity.UserSessionEntity;
import com.kubemanager.auth.adapter.out.persistence.repository.UserSessionJpaRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SessionPersistenceAdapter 통합 테스트")
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(SessionPersistenceAdapter.class)
class SessionPersistenceAdapterTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("km_auth_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> "false");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
    }

    @Autowired
    private UserSessionJpaRepository sessionRepository;

    @Autowired
    private SessionPersistenceAdapter adapter;

    @Test
    @DisplayName("세션 저장 후 refresh token hash로 사용자 ID를 조회해야 한다")
    void should_findUserIdByToken_when_sessionSaved() {
        adapter.saveSession(1L, "token-hash-abc", "127.0.0.1", "Mozilla/5.0",
                Instant.now().plusSeconds(3600));

        var result = adapter.findUserIdByRefreshTokenHash("token-hash-abc");

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(1L);
    }

    @Test
    @DisplayName("만료된 세션은 조회되지 않아야 한다")
    void should_returnEmpty_when_sessionExpired() {
        var entity = UserSessionEntity.builder()
                .userId(2L)
                .refreshTokenHash("expired-token-hash")
                .ipAddress("127.0.0.1")
                .createdAt(Instant.now().minusSeconds(7200))
                .expiresAt(Instant.now().minusSeconds(3600))
                .build();
        sessionRepository.save(entity);

        var result = adapter.findUserIdByRefreshTokenHash("expired-token-hash");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("토큰으로 세션을 폐기할 수 있어야 한다")
    void should_revokeSession_when_revokeByToken() {
        adapter.saveSession(3L, "revoke-token-hash", "192.168.1.1", "agent",
                Instant.now().plusSeconds(3600));
        assertThat(adapter.findUserIdByRefreshTokenHash("revoke-token-hash")).isPresent();

        adapter.revokeByRefreshTokenHash("revoke-token-hash");

        assertThat(adapter.findUserIdByRefreshTokenHash("revoke-token-hash")).isEmpty();
    }

    @Test
    @DisplayName("사용자 ID로 모든 세션을 폐기할 수 있어야 한다")
    void should_revokeAllSessions_when_revokeByUserId() {
        adapter.saveSession(4L, "user4-token-1", "127.0.0.1", "agent",
                Instant.now().plusSeconds(3600));
        adapter.saveSession(4L, "user4-token-2", "127.0.0.1", "agent",
                Instant.now().plusSeconds(3600));

        assertThat(adapter.findUserIdByRefreshTokenHash("user4-token-1")).isPresent();
        assertThat(adapter.findUserIdByRefreshTokenHash("user4-token-2")).isPresent();

        adapter.revokeAllByUserId(4L);

        assertThat(adapter.findUserIdByRefreshTokenHash("user4-token-1")).isEmpty();
        assertThat(adapter.findUserIdByRefreshTokenHash("user4-token-2")).isEmpty();
    }

    @Test
    @DisplayName("존재하지 않는 토큰 조회 시 빈 결과를 반환해야 한다")
    void should_returnEmpty_when_tokenNotFound() {
        var result = adapter.findUserIdByRefreshTokenHash("nonexistent-token");

        assertThat(result).isEmpty();
    }
}
