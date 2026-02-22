package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.domain.model.Node;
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
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("NodeService 단위 테스트")
class NodeServiceTest {

    @Mock private ClusterPersistencePort persistencePort;
    @Mock private ClusterKubernetesPort kubernetesPort;

    private NodeService nodeService;

    @BeforeEach
    void setUp() {
        nodeService = new NodeService(persistencePort, kubernetesPort);
    }

    @Test
    @DisplayName("클러스터의 노드 목록을 반환할 수 있다")
    void should_return_nodes_when_cluster_exists() {
        given(persistencePort.findById(1L)).willReturn(
                Optional.of(TestFixtures.connectedCluster()));
        given(kubernetesPort.listNodes("1")).willReturn(
                List.of(TestFixtures.masterNode(), TestFixtures.workerNode()));

        List<Node> nodes = nodeService.listNodes(1L);

        assertThat(nodes).hasSize(2);
        assertThat(nodes).extracting(Node::name)
                .containsExactlyInAnyOrder("master-1", "worker-1");
    }

    @Test
    @DisplayName("존재하지 않는 클러스터의 노드 목록 조회 시 예외가 발생한다")
    void should_throw_exception_when_cluster_not_found_for_nodes() {
        given(persistencePort.findById(999L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> nodeService.listNodes(999L))
                .isInstanceOf(KmException.class);
    }

    @Test
    @DisplayName("특정 노드를 이름으로 조회할 수 있다")
    void should_return_node_when_found_by_name() {
        given(persistencePort.findById(1L)).willReturn(
                Optional.of(TestFixtures.connectedCluster()));
        given(kubernetesPort.getNode("1", "worker-1")).willReturn(TestFixtures.workerNode());

        Node node = nodeService.getNode(1L, "worker-1");

        assertThat(node.name()).isEqualTo("worker-1");
    }

    @Test
    @DisplayName("삭제된 클러스터의 노드 조회 시 예외가 발생한다")
    void should_throw_exception_when_cluster_deleted() {
        given(persistencePort.findById(1L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> nodeService.getNode(1L, "node-1"))
                .isInstanceOf(KmException.class);
    }
}
