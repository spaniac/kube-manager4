package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.out.ClusterEventPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort.K8sConnectionResult;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.application.port.out.EncryptionPort;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.support.TestFixtures;
import com.kubemanager.common.core.exception.KmException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
@DisplayName("HealthCheckService 단위 테스트")
class HealthCheckServiceTest {

    @Mock private ClusterPersistencePort persistencePort;
    @Mock private ClusterKubernetesPort kubernetesPort;
    @Mock private ClusterEventPort eventPort;
    @Mock private EncryptionPort encryptionPort;

    private HealthCheckService healthCheckService;

    @BeforeEach
    void setUp() {
        healthCheckService = new HealthCheckService(
                persistencePort, kubernetesPort, eventPort, encryptionPort);
    }

    @Test
    @DisplayName("헬스체크 성공 시 CONNECTED 상태로 업데이트된다")
    void should_update_to_connected_when_health_check_succeeds() {
        Cluster cluster = TestFixtures.disconnectedCluster();
        given(persistencePort.findById(2L)).willReturn(Optional.of(cluster));
        given(kubernetesPort.checkHealth("2")).willReturn(
                new K8sConnectionResult(true, "v1.28.0", 3, null, null));
        Cluster updated = cluster.withHealthInfo(ClusterStatus.CONNECTED, "v1.28.0", 3);
        given(persistencePort.save(any())).willReturn(updated);

        Cluster result = healthCheckService.checkHealth(2L);

        assertThat(result.status()).isEqualTo(ClusterStatus.CONNECTED);
        then(persistencePort).should().saveStatusLog(any(), any(), any(), anyString());
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("헬스체크 실패 시 DISCONNECTED 상태로 업데이트된다")
    void should_update_to_disconnected_when_health_check_fails() {
        Cluster cluster = TestFixtures.connectedCluster();
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));
        given(kubernetesPort.checkHealth("1")).willReturn(
                new K8sConnectionResult(false, null, 0, null, "Connection refused"));
        Cluster updated = cluster.withHealthInfo(ClusterStatus.DISCONNECTED, cluster.version(), cluster.nodeCount());
        given(persistencePort.save(any())).willReturn(updated);

        Cluster result = healthCheckService.checkHealth(1L);

        assertThat(result.status()).isEqualTo(ClusterStatus.DISCONNECTED);
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("이미 CONNECTED인 클러스터 헬스체크 성공 시 이벤트가 발행되지 않는다")
    void should_not_publish_event_when_status_unchanged() {
        Cluster cluster = TestFixtures.connectedCluster();
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));
        given(kubernetesPort.checkHealth("1")).willReturn(
                new K8sConnectionResult(true, "v1.28.0", 3, null, null));
        given(persistencePort.save(any())).willReturn(cluster);

        healthCheckService.checkHealth(1L);

        then(eventPort).should(never()).publish(any());
    }

    @Test
    @DisplayName("존재하지 않는 클러스터 헬스체크 시 예외가 발생한다")
    void should_throw_exception_when_cluster_not_found() {
        given(persistencePort.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> healthCheckService.checkHealth(999L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("활성 클러스터가 없으면 checkAllClusters가 아무 작업도 하지 않는다")
    void should_do_nothing_when_no_active_clusters() {
        given(persistencePort.findAllActive()).willReturn(List.of());

        healthCheckService.checkAllClusters();

        then(kubernetesPort).should(never()).checkHealth(anyString());
    }
}
