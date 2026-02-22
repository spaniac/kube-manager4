package com.kubemanager.auth.adapter.out.persistence;

import com.kubemanager.auth.adapter.out.persistence.adapter.PersistenceMapper;
import com.kubemanager.auth.adapter.out.persistence.adapter.UserPersistenceAdapter;
import com.kubemanager.auth.adapter.out.persistence.entity.UserEntity;
import com.kubemanager.auth.adapter.out.persistence.repository.UserJpaRepository;
import com.kubemanager.auth.domain.model.UserStatus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UserPersistenceAdapter 통합 테스트")
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({UserPersistenceAdapter.class, PersistenceMapper.class})
class UserPersistenceAdapterTest {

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
    private UserJpaRepository userRepository;

    @Autowired
    private UserPersistenceAdapter adapter;

    private UserEntity buildUserEntity(String username, String email) {
        return UserEntity.builder()
                .username(username)
                .email(email)
                .passwordHash("$2a$10$hashedpassword")
                .displayName("Test User")
                .status(UserStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("사용자 저장 후 ID로 조회해야 한다")
    void should_findById_when_userSaved() {
        var entity = buildUserEntity("findbyid_user", "findbyid@example.com");
        var saved = userRepository.save(entity);

        var result = adapter.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().username()).isEqualTo("findbyid_user");
    }

    @Test
    @DisplayName("사용자 저장 후 username으로 조회해야 한다")
    void should_findByUsername_when_userSaved() {
        var entity = buildUserEntity("findbyusername", "findbyusername@example.com");
        userRepository.save(entity);

        var result = adapter.findByUsername("findbyusername");

        assertThat(result).isPresent();
        assertThat(result.get().email()).isEqualTo("findbyusername@example.com");
    }

    @Test
    @DisplayName("사용자 저장 후 이메일로 조회해야 한다")
    void should_findByEmail_when_userSaved() {
        var entity = buildUserEntity("findbyemail_u", "findbyemail@example.com");
        userRepository.save(entity);

        var result = adapter.findByEmail("findbyemail@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().username()).isEqualTo("findbyemail_u");
    }

    @Test
    @DisplayName("삭제된 사용자는 ID로 조회되지 않아야 한다")
    void should_returnEmpty_when_userDeleted() {
        var entity = buildUserEntity("deleted_user", "deleted@example.com");
        entity.setDeletedAt(Instant.now());
        var saved = userRepository.save(entity);

        var result = adapter.findById(saved.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("username 존재 여부를 올바르게 반환해야 한다")
    void should_returnTrue_when_usernameExists() {
        var entity = buildUserEntity("existsuser", "exists@example.com");
        userRepository.save(entity);

        assertThat(adapter.existsByUsername("existsuser")).isTrue();
        assertThat(adapter.existsByUsername("nonexistent_xyz")).isFalse();
    }

    @Test
    @DisplayName("이메일 존재 여부를 올바르게 반환해야 한다")
    void should_returnTrue_when_emailExists() {
        var entity = buildUserEntity("emailexists_u", "emailexists@example.com");
        userRepository.save(entity);

        assertThat(adapter.existsByEmail("emailexists@example.com")).isTrue();
        assertThat(adapter.existsByEmail("nonexistent@example.com")).isFalse();
    }

    @Test
    @DisplayName("필터 없이 전체 사용자 페이지 조회해야 한다")
    void should_returnPage_when_findAllWithoutFilters() {
        userRepository.save(buildUserEntity("page_user1", "page1@example.com"));
        userRepository.save(buildUserEntity("page_user2", "page2@example.com"));

        var result = adapter.findAll(PageRequest.of(0, 10), null, null);

        assertThat(result.items()).isNotEmpty();
    }

    @Test
    @DisplayName("status 필터로 사용자를 조회해야 한다")
    void should_filterByStatus_when_statusProvided() {
        var active = buildUserEntity("status_active", "status_active@example.com");
        var inactive = UserEntity.builder()
                .username("status_inactive")
                .email("status_inactive@example.com")
                .passwordHash("hash")
                .status(UserStatus.INACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        userRepository.save(active);
        userRepository.save(inactive);

        var result = adapter.findAll(PageRequest.of(0, 20), null, UserStatus.INACTIVE);

        assertThat(result.items()).allMatch(u -> u.status() == UserStatus.INACTIVE);
    }

    @Test
    @DisplayName("검색어로 사용자를 필터링해야 한다")
    void should_filterBySearch_when_searchProvided() {
        userRepository.save(buildUserEntity("searchable_user", "searchable@example.com"));

        var result = adapter.findAll(PageRequest.of(0, 10), "searchable", null);

        assertThat(result.items()).anyMatch(u -> u.username().contains("searchable"));
    }
}
