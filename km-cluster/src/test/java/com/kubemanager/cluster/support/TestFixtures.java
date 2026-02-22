package com.kubemanager.cluster.support;

import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.cluster.domain.model.Node;
import com.kubemanager.cluster.domain.model.NodeResources;
import com.kubemanager.cluster.domain.model.NodeStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class TestFixtures {

    private TestFixtures() {}

    public static Cluster connectedCluster() {
        return new Cluster(
                1L, "test-cluster", "Test Cluster", "A test cluster",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                validKubeconfig(), "https://kubernetes.example.com:6443",
                ClusterStatus.CONNECTED, "v1.28.0", 3,
                Instant.now().minusSeconds(60), Map.of(),
                1L, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600),
                null, 1, List.of()
        );
    }

    public static Cluster disconnectedCluster() {
        return new Cluster(
                2L, "disconnected-cluster", "Disconnected Cluster", "A disconnected cluster",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                validKubeconfig(), "https://k8s-down.example.com:6443",
                ClusterStatus.DISCONNECTED, "v1.27.0", 0,
                Instant.now().minusSeconds(3600), Map.of(),
                1L, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600),
                null, 1, List.of()
        );
    }

    public static Cluster pendingCluster() {
        return new Cluster(
                3L, "pending-cluster", "Pending Cluster", "A pending cluster",
                ClusterType.K8S, ClusterConnectionType.DIRECT,
                validKubeconfig(), "https://k8s-pending.example.com:6443",
                ClusterStatus.PENDING, null, 0,
                null, Map.of(),
                1L, Instant.now().minusSeconds(300), Instant.now().minusSeconds(300),
                null, 1, List.of()
        );
    }

    public static Node defaultNode() {
        return new Node(
                "node-1", NodeStatus.READY,
                List.of("worker"),
                "v1.28.0", "Ubuntu 22.04", "containerd://1.7.0",
                new NodeResources("2", "4Gi", "110"),
                new NodeResources("2", "4Gi", "110"),
                Map.of("kubernetes.io/hostname", "node-1")
        );
    }

    public static Node masterNode() {
        return new Node(
                "master-1", NodeStatus.READY,
                List.of("control-plane", "master"),
                "v1.28.0", "Ubuntu 22.04", "containerd://1.7.0",
                new NodeResources("4", "8Gi", "110"),
                new NodeResources("4", "8Gi", "110"),
                Map.of("kubernetes.io/hostname", "master-1", "node-role.kubernetes.io/control-plane", "")
        );
    }

    public static Node workerNode() {
        return new Node(
                "worker-1", NodeStatus.READY,
                List.of("worker"),
                "v1.28.0", "Ubuntu 22.04", "containerd://1.7.0",
                new NodeResources("8", "16Gi", "110"),
                new NodeResources("8", "16Gi", "110"),
                Map.of("kubernetes.io/hostname", "worker-1")
        );
    }

    public static String validKubeconfig() {
        return """
                apiVersion: v1
                clusters:
                - cluster:
                    server: https://kubernetes.example.com:6443
                    insecure-skip-tls-verify: true
                  name: test-cluster
                contexts:
                - context:
                    cluster: test-cluster
                    user: test-user
                  name: test-context
                current-context: test-context
                kind: Config
                preferences: {}
                users:
                - name: test-user
                  user:
                    token: test-token-abc123
                """;
    }
}
