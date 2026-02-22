package com.kubemanager.cluster.domain.model;

import com.kubemanager.cluster.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Cluster 도메인 모델 단위 테스트")
class ClusterTest {

    @Test
    @DisplayName("CONNECTED 상태이면 isConnected()가 true를 반환한다")
    void should_return_true_when_status_connected() {
        Cluster cluster = TestFixtures.connectedCluster();

        assertThat(cluster.isConnected()).isTrue();
    }

    @Test
    @DisplayName("DISCONNECTED 상태이면 isConnected()가 false를 반환한다")
    void should_return_false_when_status_disconnected() {
        Cluster cluster = TestFixtures.disconnectedCluster();

        assertThat(cluster.isConnected()).isFalse();
    }

    @Test
    @DisplayName("deletedAt이 null이면 isDeleted()가 false를 반환한다")
    void should_return_false_when_not_deleted() {
        Cluster cluster = TestFixtures.connectedCluster();

        assertThat(cluster.isDeleted()).isFalse();
    }

    @Test
    @DisplayName("deletedAt이 설정된 경우 isDeleted()가 true를 반환한다")
    void should_return_true_when_deleted_at_set() {
        Cluster cluster = new Cluster(
                1L, "deleted", "Deleted", "desc", ClusterType.K8S,
                ClusterConnectionType.DIRECT, "kc", "url",
                ClusterStatus.DISCONNECTED, "v1", 0, null, java.util.Map.of(),
                1L, Instant.now(), Instant.now(), Instant.now(), 1, java.util.List.of());

        assertThat(cluster.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("withStatus()로 상태를 변경한 새 인스턴스를 반환한다")
    void should_return_new_instance_with_new_status_when_with_status() {
        Cluster cluster = TestFixtures.connectedCluster();

        Cluster updated = cluster.withStatus(ClusterStatus.DEGRADED);

        assertThat(updated.status()).isEqualTo(ClusterStatus.DEGRADED);
        assertThat(cluster.status()).isEqualTo(ClusterStatus.CONNECTED); // original unchanged
    }

    @Test
    @DisplayName("withHealthInfo()로 헬스 정보가 업데이트된 새 인스턴스를 반환한다")
    void should_return_new_instance_with_health_info_when_with_health_info() {
        Cluster cluster = TestFixtures.disconnectedCluster();

        Cluster updated = cluster.withHealthInfo(ClusterStatus.CONNECTED, "v1.29.0", 5);

        assertThat(updated.status()).isEqualTo(ClusterStatus.CONNECTED);
        assertThat(updated.version()).isEqualTo("v1.29.0");
        assertThat(updated.nodeCount()).isEqualTo(5);
        assertThat(updated.lastHeartbeatAt()).isNotNull();
    }

    @Test
    @DisplayName("PENDING 상태 클러스터는 isConnected()가 false를 반환한다")
    void should_return_false_when_pending() {
        Cluster cluster = TestFixtures.pendingCluster();

        assertThat(cluster.isConnected()).isFalse();
        assertThat(cluster.isDeleted()).isFalse();
    }
}
