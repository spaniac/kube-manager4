package com.kubemanager.cluster.domain;

import com.kubemanager.cluster.domain.event.ClusterDeregistered;
import com.kubemanager.cluster.domain.event.ClusterRegistered;
import com.kubemanager.cluster.domain.event.ClusterStatusChanged;
import com.kubemanager.cluster.domain.event.ClusterUpdated;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.support.TestFixtures;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Cluster 도메인 모델 및 이벤트 테스트")
class ClusterDomainTest {

    @Test
    @DisplayName("isDeleted - deletedAt이 null이면 false 반환")
    void isDeleted_returnsFalse_whenDeletedAtIsNull() {
        var cluster = TestFixtures.connectedCluster();
        assertThat(cluster.isDeleted()).isFalse();
    }

    @Test
    @DisplayName("isDeleted - deletedAt이 설정되면 true 반환")
    void isDeleted_returnsTrue_whenDeletedAtIsSet() {
        var cluster = TestFixtures.connectedCluster();
        var deleted = new Cluster(
                cluster.id(), cluster.name(), cluster.displayName(), cluster.description(),
                cluster.type(), cluster.connectionType(), cluster.kubeconfigEncrypted(),
                cluster.apiServerUrl(), cluster.status(), cluster.version(), cluster.nodeCount(),
                cluster.lastHeartbeatAt(), cluster.metadata(), cluster.createdBy(),
                cluster.createdAt(), cluster.updatedAt(), Instant.now(),
                cluster.versionNum(), cluster.labels()
        );
        assertThat(deleted.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("isConnected - CONNECTED 상태이면 true 반환")
    void isConnected_returnsTrue_whenStatusIsConnected() {
        var cluster = TestFixtures.connectedCluster();
        assertThat(cluster.isConnected()).isTrue();
    }

    @Test
    @DisplayName("isConnected - DISCONNECTED 상태이면 false 반환")
    void isConnected_returnsFalse_whenStatusIsDisconnected() {
        var cluster = TestFixtures.disconnectedCluster();
        assertThat(cluster.isConnected()).isFalse();
    }

    @Test
    @DisplayName("withStatus - 새로운 상태로 Cluster 레코드가 복사된다")
    void withStatus_createsNewClusterWithNewStatus() {
        var cluster = TestFixtures.connectedCluster();
        var updated = cluster.withStatus(ClusterStatus.DISCONNECTED);
        assertThat(updated.status()).isEqualTo(ClusterStatus.DISCONNECTED);
        assertThat(updated.id()).isEqualTo(cluster.id());
        assertThat(updated.name()).isEqualTo(cluster.name());
    }

    @Test
    @DisplayName("withHealthInfo - 버전, 노드수, heartbeat가 갱신된다")
    void withHealthInfo_updatesVersionAndNodeCount() {
        var cluster = TestFixtures.connectedCluster();
        var updated = cluster.withHealthInfo(ClusterStatus.CONNECTED, "v1.29.0", 5);
        assertThat(updated.version()).isEqualTo("v1.29.0");
        assertThat(updated.nodeCount()).isEqualTo(5);
        assertThat(updated.lastHeartbeatAt()).isAfter(cluster.lastHeartbeatAt());
    }

    @Test
    @DisplayName("ClusterRegistered 이벤트는 올바른 eventType을 가진다")
    void clusterRegistered_event_has_correct_eventType() {
        var event = new ClusterRegistered(1L, "test-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_REGISTERED");
        assertThat(event.getClusterId()).isEqualTo(1L);
        assertThat(event.getClusterName()).isEqualTo("test-cluster");
        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getOccurredAt()).isNotNull();
    }

    @Test
    @DisplayName("ClusterDeregistered 이벤트는 올바른 eventType을 가진다")
    void clusterDeregistered_event_has_correct_eventType() {
        var event = new ClusterDeregistered(2L, "dead-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_DEREGISTERED");
        assertThat(event.getClusterId()).isEqualTo(2L);
        assertThat(event.getClusterName()).isEqualTo("dead-cluster");
    }

    @Test
    @DisplayName("ClusterUpdated 이벤트는 올바른 eventType을 가진다")
    void clusterUpdated_event_has_correct_eventType() {
        var event = new ClusterUpdated(3L, "updated-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_UPDATED");
        assertThat(event.getClusterId()).isEqualTo(3L);
    }

    @Test
    @DisplayName("ClusterStatusChanged 이벤트는 이전/새 상태를 포함한다")
    void clusterStatusChanged_event_contains_statuses() {
        var event = new ClusterStatusChanged(4L,
                ClusterStatus.DISCONNECTED, ClusterStatus.CONNECTED, "health check passed");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_STATUS_CHANGED");
        assertThat(event.getPreviousStatus()).isEqualTo(ClusterStatus.DISCONNECTED);
        assertThat(event.getNewStatus()).isEqualTo(ClusterStatus.CONNECTED);
        assertThat(event.getReason()).isEqualTo("health check passed");
    }
}
