package com.kubemanager.cluster.domain.model;

import com.kubemanager.cluster.support.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Node 도메인 모델 단위 테스트")
class NodeTest {

    @Test
    @DisplayName("Node 레코드를 생성하고 기본 필드에 접근할 수 있다")
    void should_create_node_and_access_fields() {
        Node node = TestFixtures.defaultNode();

        assertThat(node.name()).isEqualTo("node-1");
        assertThat(node.status()).isEqualTo(NodeStatus.READY);
        assertThat(node.kubeletVersion()).isEqualTo("v1.28.0");
        assertThat(node.osImage()).isEqualTo("Ubuntu 22.04");
        assertThat(node.containerRuntime()).isEqualTo("containerd://1.7.0");
    }

    @Test
    @DisplayName("마스터 노드는 control-plane 역할을 포함한다")
    void should_have_control_plane_role_for_master_node() {
        Node master = TestFixtures.masterNode();

        assertThat(master.name()).isEqualTo("master-1");
        assertThat(master.roles()).contains("control-plane");
        assertThat(master.roles()).contains("master");
    }

    @Test
    @DisplayName("워커 노드는 worker 역할을 가진다")
    void should_have_worker_role_for_worker_node() {
        Node worker = TestFixtures.workerNode();

        assertThat(worker.name()).isEqualTo("worker-1");
        assertThat(worker.roles()).containsExactly("worker");
    }

    @Test
    @DisplayName("Node의 allocatable 리소스에 접근할 수 있다")
    void should_access_allocatable_resources() {
        Node node = TestFixtures.workerNode();

        assertThat(node.allocatable()).isNotNull();
        assertThat(node.allocatable().cpu()).isEqualTo("8");
        assertThat(node.allocatable().memory()).isEqualTo("16Gi");
        assertThat(node.allocatable().pods()).isEqualTo("110");
    }

    @Test
    @DisplayName("Node의 capacity 리소스에 접근할 수 있다")
    void should_access_capacity_resources() {
        Node node = TestFixtures.masterNode();

        assertThat(node.capacity()).isNotNull();
        assertThat(node.capacity().cpu()).isEqualTo("4");
        assertThat(node.capacity().memory()).isEqualTo("8Gi");
    }

    @Test
    @DisplayName("Node의 labels 맵에 접근할 수 있다")
    void should_access_node_labels() {
        Node node = TestFixtures.masterNode();

        assertThat(node.labels()).containsKey("kubernetes.io/hostname");
        assertThat(node.labels().get("kubernetes.io/hostname")).isEqualTo("master-1");
    }

    @Test
    @DisplayName("READY 상태 노드를 생성할 수 있다")
    void should_create_ready_node() {
        Node node = new Node(
                "ready-node", NodeStatus.READY,
                List.of("worker"), "v1.28.0", "Ubuntu 22.04", "containerd://1.7.0",
                new NodeResources("4", "8Gi", "110"),
                new NodeResources("4", "8Gi", "110"),
                Map.of("app", "test")
        );

        assertThat(node.status()).isEqualTo(NodeStatus.READY);
    }

    @Test
    @DisplayName("NodeResources 레코드는 cpu, memory, pods 필드를 가진다")
    void should_create_node_resources_and_access_fields() {
        NodeResources resources = new NodeResources("16", "32Gi", "250");

        assertThat(resources.cpu()).isEqualTo("16");
        assertThat(resources.memory()).isEqualTo("32Gi");
        assertThat(resources.pods()).isEqualTo("250");
    }
}
