package com.kubemanager.cluster.domain.event;

import com.kubemanager.cluster.domain.model.ClusterStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("Cluster 도메인 이벤트 단위 테스트")
class ClusterEventsTest {

    @Test
    @DisplayName("ClusterRegistered 이벤트를 생성할 수 있다")
    void should_create_cluster_registered_event() {
        ClusterRegistered event = new ClusterRegistered(1L, "test-cluster");

        assertThat(event.getClusterId()).isEqualTo(1L);
        assertThat(event.getClusterName()).isEqualTo("test-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_REGISTERED");
        assertThat(event.getEventId()).isNotNull();
        assertThatCode(() -> UUID.fromString(event.getEventId())).doesNotThrowAnyException();
        assertThat(event.getOccurredAt()).isNotNull();
    }

    @Test
    @DisplayName("ClusterDeregistered 이벤트를 생성할 수 있다")
    void should_create_cluster_deregistered_event() {
        ClusterDeregistered event = new ClusterDeregistered(2L, "deregistered-cluster");

        assertThat(event.getClusterId()).isEqualTo(2L);
        assertThat(event.getClusterName()).isEqualTo("deregistered-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_DEREGISTERED");
    }

    @Test
    @DisplayName("ClusterStatusChanged 이벤트를 생성할 수 있다")
    void should_create_cluster_status_changed_event() {
        ClusterStatusChanged event = new ClusterStatusChanged(
                3L, ClusterStatus.CONNECTED, ClusterStatus.DISCONNECTED, "Connection lost");

        assertThat(event.getClusterId()).isEqualTo(3L);
        assertThat(event.getPreviousStatus()).isEqualTo(ClusterStatus.CONNECTED);
        assertThat(event.getNewStatus()).isEqualTo(ClusterStatus.DISCONNECTED);
        assertThat(event.getReason()).isEqualTo("Connection lost");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_STATUS_CHANGED");
    }

    @Test
    @DisplayName("ClusterUpdated 이벤트를 생성할 수 있다")
    void should_create_cluster_updated_event() {
        ClusterUpdated event = new ClusterUpdated(4L, "updated-cluster");

        assertThat(event.getClusterId()).isEqualTo(4L);
        assertThat(event.getClusterName()).isEqualTo("updated-cluster");
        assertThat(event.getEventType()).isEqualTo("CLUSTER_UPDATED");
    }

    @Test
    @DisplayName("각 이벤트는 고유한 eventId를 가진다")
    void should_have_unique_event_ids() {
        ClusterRegistered event1 = new ClusterRegistered(1L, "cluster");
        ClusterRegistered event2 = new ClusterRegistered(1L, "cluster");

        assertThat(event1.getEventId()).isNotEqualTo(event2.getEventId());
    }
}
