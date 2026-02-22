package com.kubemanager.cluster.adapter.out.persistence;

import com.kubemanager.cluster.adapter.out.persistence.adapter.ClusterPersistenceAdapter;
import com.kubemanager.cluster.adapter.out.persistence.repository.ClusterJpaRepository;
import com.kubemanager.cluster.adapter.out.persistence.repository.ClusterStatusLogJpaRepository;
import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.cluster.support.TestFixtures;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Import(ClusterPersistenceAdapter.class)
@DisplayName("ClusterPersistenceAdapter 통합 테스트")
class ClusterPersistenceAdapterTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("km_cluster_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.jpa.properties.hibernate.default_schema", () -> "km_cluster");
    }

    @Autowired
    private ClusterPersistenceAdapter adapter;

    @Autowired
    private ClusterJpaRepository clusterRepository;

    @Autowired
    private ClusterStatusLogJpaRepository statusLogRepository;

    @Test
    @DisplayName("save - 클러스터를 저장하고 ID가 생성된다")
    void save_shouldPersistCluster() {
        var cluster = TestFixtures.connectedCluster();
        // New cluster without an ID
        var newCluster = new com.kubemanager.cluster.domain.model.Cluster(
                null, "save-test-cluster", "Save Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(),
                "https://k8s.example.com:6443",
                ClusterStatus.PENDING, null, 0,
                null, java.util.Map.of(),
                1L,
                java.time.Instant.now(), java.time.Instant.now(),
                null, 0, java.util.List.of()
        );

        var saved = adapter.save(newCluster);

        assertThat(saved.id()).isNotNull();
        assertThat(saved.name()).isEqualTo("save-test-cluster");
        assertThat(saved.status()).isEqualTo(ClusterStatus.PENDING);
    }

    @Test
    @DisplayName("findById - 저장된 클러스터를 ID로 조회한다")
    void findById_shouldReturnCluster_whenExists() {
        var newCluster = new com.kubemanager.cluster.domain.model.Cluster(
                null, "find-test-cluster", "Find Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(),
                "https://k8s-find.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 3,
                java.time.Instant.now(), java.util.Map.of(),
                1L,
                java.time.Instant.now(), java.time.Instant.now(),
                null, 0, java.util.List.of()
        );
        var saved = adapter.save(newCluster);

        var found = adapter.findById(saved.id());

        assertThat(found).isPresent();
        assertThat(found.get().name()).isEqualTo("find-test-cluster");
    }

    @Test
    @DisplayName("findById - 존재하지 않는 ID는 empty를 반환한다")
    void findById_shouldReturnEmpty_whenNotExists() {
        var result = adapter.findById(999999L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("existsByName - 중복된 이름은 true를 반환한다")
    void existsByName_shouldReturnTrue_whenNameExists() {
        var newCluster = new com.kubemanager.cluster.domain.model.Cluster(
                null, "exists-test-cluster", "Exists Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(),
                "https://k8s-exists.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 1,
                java.time.Instant.now(), java.util.Map.of(),
                1L,
                java.time.Instant.now(), java.time.Instant.now(),
                null, 0, java.util.List.of()
        );
        adapter.save(newCluster);

        assertThat(adapter.existsByName("exists-test-cluster")).isTrue();
        assertThat(adapter.existsByName("nonexistent-cluster")).isFalse();
    }

    @Test
    @DisplayName("softDelete - 삭제 후 findById로 조회되지 않는다")
    void softDelete_shouldMakeClusterInvisible() {
        var newCluster = new com.kubemanager.cluster.domain.model.Cluster(
                null, "delete-test-cluster", "Delete Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(),
                "https://k8s-delete.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 1,
                java.time.Instant.now(), java.util.Map.of(),
                1L,
                java.time.Instant.now(), java.time.Instant.now(),
                null, 0, java.util.List.of()
        );
        var saved = adapter.save(newCluster);

        adapter.softDelete(saved.id());

        assertThat(adapter.findById(saved.id())).isEmpty();
    }

    @Test
    @DisplayName("findAll - 페이지네이션으로 클러스터 목록을 반환한다")
    void findAll_shouldReturnPagedResults() {
        // Save two clusters
        for (int i = 1; i <= 2; i++) {
            var c = new com.kubemanager.cluster.domain.model.Cluster(
                    null, "page-cluster-" + i, "Page Test " + i, "desc",
                    ClusterType.K8S, ClusterConnectionType.DIRECT,
                    TestFixtures.validKubeconfig(),
                    "https://k8s-page-" + i + ".example.com:6443",
                    ClusterStatus.CONNECTED, "v1.28.0", i,
                    java.time.Instant.now(), java.util.Map.of(),
                    1L,
                    java.time.Instant.now(), java.time.Instant.now(),
                    null, 0, java.util.List.of()
            );
            adapter.save(c);
        }

        var result = adapter.findAll(PageRequest.of(0, 10), null, null, null, null, null);

        assertThat(result.items()).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("saveStatusLog - 상태 변경 로그가 저장된다")
    void saveStatusLog_shouldPersistLog() {
        var newCluster = new com.kubemanager.cluster.domain.model.Cluster(
                null, "log-test-cluster", "Log Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                TestFixtures.validKubeconfig(),
                "https://k8s-log.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 1,
                java.time.Instant.now(), java.util.Map.of(),
                1L,
                java.time.Instant.now(), java.time.Instant.now(),
                null, 0, java.util.List.of()
        );
        var saved = adapter.save(newCluster);

        adapter.saveStatusLog(saved.id(), ClusterStatus.DISCONNECTED, ClusterStatus.CONNECTED, "health check passed");

        var logs = statusLogRepository.findAll();
        assertThat(logs).anyMatch(l ->
                l.getClusterId().equals(saved.id()) &&
                l.getNewStatus().equals("CONNECTED"));
    }
}
