package com.kubemanager.cluster.application.port.out;

import com.kubemanager.cluster.domain.model.Node;

import java.util.List;

public interface ClusterKubernetesPort {

    record K8sConnectionResult(
            boolean success,
            String version,
            int nodeCount,
            String apiServerUrl,
            String errorMessage
    ) {}

    record ClusterMetrics(
            int totalPods,
            int runningPods,
            double cpuUsagePercent,
            double memoryUsagePercent
    ) {}

    K8sConnectionResult testConnection(String kubeconfig);

    K8sConnectionResult checkHealth(String clusterId);

    List<Node> listNodes(String clusterId);

    Node getNode(String clusterId, String nodeName);

    void registerClient(String clusterId, String kubeconfig);

    void deregisterClient(String clusterId);

    ClusterMetrics getClusterMetrics(String clusterId);
}
