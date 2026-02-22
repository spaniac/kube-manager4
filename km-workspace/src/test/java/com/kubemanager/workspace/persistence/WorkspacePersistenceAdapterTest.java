package com.kubemanager.workspace.persistence;

import com.kubemanager.workspace.adapter.out.persistence.adapter.WorkspacePersistenceAdapter;
import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceEntity;
import com.kubemanager.workspace.adapter.out.persistence.mapper.PersistenceMapper;
import com.kubemanager.workspace.adapter.out.persistence.repository.NamespaceBindingJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceMemberJpaRepository;
import com.kubemanager.workspace.adapter.out.persistence.repository.WorkspaceQuotaJpaRepository;
import com.kubemanager.workspace.domain.model.WorkspaceStatus;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@Import({WorkspacePersistenceAdapter.class, PersistenceMapper.class})
class WorkspacePersistenceAdapterTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("km_workspace_test")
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
    private WorkspaceJpaRepository workspaceRepository;

    @Test
    void save_andFindById_shouldWork() {
        var entity = WorkspaceEntity.builder()
                .name("test-ws")
                .displayName("Test WS")
                .ownerId(1L)
                .status(WorkspaceStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        var saved = workspaceRepository.save(entity);

        assertThat(saved.getId()).isNotNull();
        assertThat(workspaceRepository.findActiveById(saved.getId())).isPresent();
    }

    @Test
    void existsByName_shouldReturnTrue_whenNameExists() {
        var entity = WorkspaceEntity.builder()
                .name("existing-ws")
                .ownerId(1L)
                .status(WorkspaceStatus.ACTIVE)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        workspaceRepository.save(entity);

        assertThat(workspaceRepository.existsByNameAndDeletedAtIsNull("existing-ws")).isTrue();
        assertThat(workspaceRepository.existsByNameAndDeletedAtIsNull("non-existing")).isFalse();
    }
}
