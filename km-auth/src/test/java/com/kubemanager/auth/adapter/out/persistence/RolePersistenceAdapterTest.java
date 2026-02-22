package com.kubemanager.auth.adapter.out.persistence;

import com.kubemanager.auth.adapter.out.persistence.adapter.PersistenceMapper;
import com.kubemanager.auth.adapter.out.persistence.adapter.RolePersistenceAdapter;
import com.kubemanager.auth.adapter.out.persistence.entity.RoleEntity;
import com.kubemanager.auth.adapter.out.persistence.repository.RoleBindingJpaRepository;
import com.kubemanager.auth.adapter.out.persistence.repository.RoleJpaRepository;
import com.kubemanager.auth.domain.model.RoleScope;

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

@DisplayName("RolePersistenceAdapter 통합 테스트")
@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({RolePersistenceAdapter.class, PersistenceMapper.class})
class RolePersistenceAdapterTest {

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
    private RoleJpaRepository roleRepository;

    @Autowired
    private RoleBindingJpaRepository bindingRepository;

    @Autowired
    private RolePersistenceAdapter adapter;

    private RoleEntity buildRoleEntity(String name, RoleScope scope) {
        return RoleEntity.builder()
                .name(name)
                .scope(scope)
                .displayName(name + " Display")
                .description("Description for " + name)
                .permissions("[]")
                .builtIn(false)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("역할 저장 후 ID로 조회해야 한다")
    void should_findById_when_roleSaved() {
        var entity = buildRoleEntity("TEST_ROLE_A", RoleScope.PLATFORM);
        var saved = roleRepository.save(entity);

        var result = adapter.findById(saved.getId());

        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo("TEST_ROLE_A");
    }

    @Test
    @DisplayName("역할 저장 후 전체 목록에 포함되어야 한다")
    void should_returnAllRoles_when_findAll() {
        roleRepository.save(buildRoleEntity("ROLE_LIST_A", RoleScope.PLATFORM));
        roleRepository.save(buildRoleEntity("ROLE_LIST_B", RoleScope.CLUSTER));

        var result = adapter.findAll();

        assertThat(result).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("name과 scope로 역할 존재 여부를 확인해야 한다")
    void should_returnTrue_when_existsByNameAndScope() {
        roleRepository.save(buildRoleEntity("UNIQUE_TEST_ROLE", RoleScope.CLUSTER));

        assertThat(adapter.existsByNameAndScope("UNIQUE_TEST_ROLE", RoleScope.CLUSTER)).isTrue();
        assertThat(adapter.existsByNameAndScope("UNIQUE_TEST_ROLE", RoleScope.PLATFORM)).isFalse();
        assertThat(adapter.existsByNameAndScope("OTHER_ROLE", RoleScope.CLUSTER)).isFalse();
    }

    @Test
    @DisplayName("역할을 삭제할 수 있어야 한다")
    void should_deleteRole_when_deleteById() {
        var entity = buildRoleEntity("DELETABLE_ROLE", RoleScope.WORKSPACE);
        var saved = roleRepository.save(entity);

        adapter.deleteById(saved.getId());

        assertThat(roleRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("존재하지 않는 ID로 조회하면 빈 결과를 반환해야 한다")
    void should_returnEmpty_when_idNotFound() {
        var result = adapter.findById(99999L);

        assertThat(result).isEmpty();
    }
}
