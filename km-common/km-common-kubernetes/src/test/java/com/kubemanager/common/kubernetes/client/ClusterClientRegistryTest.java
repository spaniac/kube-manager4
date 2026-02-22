package com.kubemanager.common.kubernetes.client;

import com.kubemanager.common.core.exception.KmException;
import io.fabric8.kubernetes.client.KubernetesClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClusterClientRegistry 단위 테스트")
class ClusterClientRegistryTest {

    private ClusterClientRegistry registry;

    @Mock
    private ClusterClientFactory factory;

    @Mock
    private KubernetesClient mockClient;

    @BeforeEach
    void setUp() {
        registry = new ClusterClientRegistry(factory);
    }

    @Test
    @DisplayName("클러스터를 등록하면 ManagedCluster가 반환된다")
    void should_return_managed_cluster_when_registered() {
        given(factory.create(anyString())).willReturn(mockClient);

        ClusterClientRegistry.ManagedCluster managed = registry.register("cluster-1", "kubeconfig-yaml");

        assertThat(managed).isNotNull();
        assertThat(managed.clusterId()).isEqualTo("cluster-1");
        assertThat(managed.client()).isEqualTo(mockClient);
        assertThat(managed.registeredAt()).isNotNull();
        assertThat(managed.healthStatus().get()).isEqualTo("UNKNOWN");
    }

    @Test
    @DisplayName("등록된 클러스터의 클라이언트를 조회할 수 있다")
    void should_return_client_when_cluster_registered() {
        given(factory.create(anyString())).willReturn(mockClient);
        registry.register("cluster-2", "kubeconfig");

        KubernetesClient client = registry.getClient("cluster-2");

        assertThat(client).isEqualTo(mockClient);
    }

    @Test
    @DisplayName("등록되지 않은 클러스터 조회 시 KmException이 발생한다")
    void should_throw_exception_when_cluster_not_registered() {
        assertThatThrownBy(() -> registry.getClient("nonexistent-cluster"))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("클러스터 등록 해제 후 조회 시 KmException이 발생한다")
    void should_throw_exception_when_cluster_deregistered() {
        given(factory.create(anyString())).willReturn(mockClient);
        registry.register("cluster-3", "kubeconfig");

        registry.deregister("cluster-3");

        assertThatThrownBy(() -> registry.getClient("cluster-3"))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("등록된 클러스터 ID 목록을 반환한다")
    void should_return_registered_cluster_ids() {
        given(factory.create(anyString())).willReturn(mockClient);
        registry.register("cluster-a", "kubeconfig");
        registry.register("cluster-b", "kubeconfig");

        var ids = registry.getRegisteredClusterIds();

        assertThat(ids).containsExactlyInAnyOrder("cluster-a", "cluster-b");
    }

    @Test
    @DisplayName("등록 해제 시 클라이언트 close()가 호출된다")
    void should_close_client_when_deregistered() {
        given(factory.create(anyString())).willReturn(mockClient);
        registry.register("cluster-close", "kubeconfig");

        registry.deregister("cluster-close");

        verify(mockClient).close();
    }
}
