package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.in.RegisterClusterUseCase.RegisterClusterCommand;
import com.kubemanager.cluster.application.port.in.UpdateClusterUseCase;
import com.kubemanager.cluster.application.port.out.ClusterEventPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort.K8sConnectionResult;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.application.port.out.EncryptionPort;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.cluster.support.TestFixtures;
import com.kubemanager.common.core.exception.KmException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClusterService 단위 테스트")
class ClusterServiceTest {

    @Mock private ClusterPersistencePort persistencePort;
    @Mock private ClusterKubernetesPort kubernetesPort;
    @Mock private ClusterEventPort eventPort;
    @Mock private EncryptionPort encryptionPort;

    private ClusterService clusterService;

    @BeforeEach
    void setUp() {
        clusterService = new ClusterService(persistencePort, kubernetesPort, eventPort, encryptionPort);
    }

    private static final String VALID_KUBECONFIG = TestFixtures.validKubeconfig();

    @Test
    @DisplayName("유효한 kubeconfig로 클러스터를 등록할 수 있다")
    void should_register_cluster_when_valid_kubeconfig() {
        Cluster saved = TestFixtures.connectedCluster();
        given(persistencePort.existsByName("test-cluster")).willReturn(false);
        given(kubernetesPort.testConnection(anyString())).willReturn(
                new K8sConnectionResult(true, "v1.28.0", 3,
                        "https://kubernetes.example.com:6443", null));
        given(encryptionPort.encrypt(anyString())).willReturn("encrypted-kubeconfig");
        given(persistencePort.save(any())).willReturn(saved);
        given(persistencePort.findById(anyLong())).willReturn(Optional.of(saved));

        Cluster result = clusterService.register(new RegisterClusterCommand(
                "test-cluster", "Test Cluster", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                VALID_KUBECONFIG, Map.of()));

        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("test-cluster");
        then(eventPort).should().publish(any());
        then(kubernetesPort).should().registerClient(anyString(), anyString());
    }

    @Test
    @DisplayName("중복된 클러스터 이름으로 등록 시 예외가 발생한다")
    void should_throw_exception_when_cluster_name_duplicate() {
        given(persistencePort.existsByName("test-cluster")).willReturn(true);

        assertThatThrownBy(() -> clusterService.register(new RegisterClusterCommand(
                "test-cluster", "Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                VALID_KUBECONFIG, Map.of())))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("K8s 연결 실패 시 예외가 발생한다")
    void should_throw_exception_when_k8s_connection_fails() {
        given(persistencePort.existsByName("test-cluster")).willReturn(false);
        given(kubernetesPort.testConnection(anyString())).willReturn(
                new K8sConnectionResult(false, null, 0, null, "Connection refused"));

        assertThatThrownBy(() -> clusterService.register(new RegisterClusterCommand(
                "test-cluster", "Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                VALID_KUBECONFIG, Map.of())))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("빈 kubeconfig로 등록 시 예외가 발생한다")
    void should_throw_exception_when_kubeconfig_blank() {
        given(persistencePort.existsByName("test-cluster")).willReturn(false);

        assertThatThrownBy(() -> clusterService.register(new RegisterClusterCommand(
                "test-cluster", "Test", "desc",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                "", Map.of())))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("클러스터를 등록 해제할 수 있다")
    void should_deregister_cluster_when_exists() {
        Cluster cluster = TestFixtures.connectedCluster();
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));

        clusterService.deregister(1L);

        then(persistencePort).should().softDelete(1L);
        then(kubernetesPort).should().deregisterClient("1");
        then(eventPort).should().publish(any());
    }

    @Test
    @DisplayName("존재하지 않는 클러스터 등록 해제 시 예외가 발생한다")
    void should_throw_exception_when_deregister_not_found() {
        given(persistencePort.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> clusterService.deregister(999L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("ID로 클러스터를 조회할 수 있다")
    void should_return_cluster_when_found_by_id() {
        Cluster cluster = TestFixtures.connectedCluster();
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));

        Cluster result = clusterService.getById(1L);

        assertThat(result).isEqualTo(cluster);
    }

    @Test
    @DisplayName("삭제된 클러스터 조회 시 예외가 발생한다")
    void should_throw_exception_when_cluster_deleted() {
        Cluster deleted = new Cluster(
                1L, "del", "Del", "d", ClusterType.K8S, ClusterConnectionType.DIRECT,
                "kc", "url", ClusterStatus.DISCONNECTED, "v1", 0,
                null, java.util.Map.of(), 1L,
                java.time.Instant.now(), java.time.Instant.now(),
                java.time.Instant.now(), // deletedAt set
                1, java.util.List.of());
        given(persistencePort.findById(1L)).willReturn(Optional.of(deleted));

        assertThatThrownBy(() -> clusterService.getById(1L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("클러스터 정보를 업데이트할 수 있다")
    void should_update_cluster_when_exists() {
        Cluster cluster = TestFixtures.connectedCluster();
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));
        given(persistencePort.save(any())).willReturn(cluster);
        given(persistencePort.findById(1L)).willReturn(Optional.of(cluster));

        Cluster result = clusterService.update(new UpdateClusterUseCase.UpdateClusterCommand(
                1L, "Updated Display", "Updated desc", null));

        assertThat(result).isNotNull();
        then(eventPort).should().publish(any());
    }
}
