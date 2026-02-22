package com.kubemanager.cluster.adapter.out.kubernetes;

import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.domain.model.Node;
import com.kubemanager.cluster.domain.model.NodeResources;
import com.kubemanager.cluster.domain.model.NodeStatus;
import com.kubemanager.common.kubernetes.client.ClusterClientFactory;
import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;

import io.fabric8.kubernetes.api.model.NodeCondition;
import io.fabric8.kubernetes.api.model.Quantity;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterKubernetesAdapter implements ClusterKubernetesPort {

    private final ClusterClientFactory clientFactory;
    private final ClusterClientRegistry clientRegistry;

    @Override
    public K8sConnectionResult testConnection(String kubeconfig) {
        try (KubernetesClient client = clientFactory.create(kubeconfig)) {
            var versionInfo = client.getKubernetesVersion();
            var nodes = client.nodes().list();
            String apiServerUrl = client.getConfiguration().getMasterUrl();

            return new K8sConnectionResult(
                    true,
                    versionInfo.getGitVersion(),
                    nodes.getItems().size(),
                    apiServerUrl,
                    null
            );
        } catch (KubernetesClientException e) {
            log.warn("K8s connection test failed: {}", e.getMessage());
            return new K8sConnectionResult(false, null, 0, null, e.getMessage());
        } catch (Exception e) {
            log.warn("K8s connection test failed unexpectedly: {}", e.getMessage());
            return new K8sConnectionResult(false, null, 0, null, e.getMessage());
        }
    }

    @Override
    public K8sConnectionResult checkHealth(String clusterId) {
        try {
            KubernetesClient client = clientRegistry.getClient(clusterId);
            var versionInfo = client.getKubernetesVersion();
            var nodes = client.nodes().list();

            return new K8sConnectionResult(
                    true,
                    versionInfo.getGitVersion(),
                    nodes.getItems().size(),
                    null,
                    null
            );
        } catch (KubernetesClientException e) {
            log.warn("K8s health check failed for cluster {}: {}", clusterId, e.getMessage());
            return new K8sConnectionResult(false, null, 0, null, e.getMessage());
        } catch (Exception e) {
            log.warn("K8s health check failed for cluster {}: {}", clusterId, e.getMessage());
            return new K8sConnectionResult(false, null, 0, null, e.getMessage());
        }
    }

    @Override
    public List<Node> listNodes(String clusterId) {
        KubernetesClient client = clientRegistry.getClient(clusterId);
        var nodeList = client.nodes().list();

        return nodeList.getItems().stream()
                .map(this::toNodeDomain)
                .toList();
    }

    @Override
    public Node getNode(String clusterId, String nodeName) {
        KubernetesClient client = clientRegistry.getClient(clusterId);
        var k8sNode = client.nodes().withName(nodeName).get();

        if (k8sNode == null) {
            throw new com.kubemanager.common.core.exception.NotFoundException("Node", nodeName);
        }

        return toNodeDomain(k8sNode);
    }

    @Override
    public void registerClient(String clusterId, String kubeconfig) {
        clientRegistry.register(clusterId, kubeconfig);
    }

    @Override
    public void deregisterClient(String clusterId) {
        clientRegistry.deregister(clusterId);
    }

    @Override
    public ClusterMetrics getClusterMetrics(String clusterId) {
        try {
            KubernetesClient client = clientRegistry.getClient(clusterId);

            // Count pods
            var podList = client.pods().inAnyNamespace().list();
            int totalPods = podList.getItems().size();
            int runningPods = (int) podList.getItems().stream()
                    .filter(p -> p.getStatus() != null && "Running".equals(p.getStatus().getPhase()))
                    .count();

            // Calculate aggregate CPU/memory usage from node allocatable vs capacity
            var nodeList = client.nodes().list();
            double totalCpuCapacity = 0;
            double totalMemCapacity = 0;
            double totalCpuAllocatable = 0;
            double totalMemAllocatable = 0;

            for (var node : nodeList.getItems()) {
                var status = node.getStatus();
                if (status == null) continue;

                Map<String, Quantity> capacity = status.getCapacity();
                Map<String, Quantity> allocatable = status.getAllocatable();

                if (capacity != null) {
                    if (capacity.containsKey("cpu")) {
                        totalCpuCapacity += parseCpu(capacity.get("cpu").toString());
                    }
                    if (capacity.containsKey("memory")) {
                        totalMemCapacity += parseMemory(capacity.get("memory").toString());
                    }
                }
                if (allocatable != null) {
                    if (allocatable.containsKey("cpu")) {
                        totalCpuAllocatable += parseCpu(allocatable.get("cpu").toString());
                    }
                    if (allocatable.containsKey("memory")) {
                        totalMemAllocatable += parseMemory(allocatable.get("memory").toString());
                    }
                }
            }

            // Usage = (capacity - allocatable) / capacity * 100
            double cpuUsage = totalCpuCapacity > 0
                    ? (totalCpuCapacity - totalCpuAllocatable) / totalCpuCapacity * 100.0 : 0.0;
            double memUsage = totalMemCapacity > 0
                    ? (totalMemCapacity - totalMemAllocatable) / totalMemCapacity * 100.0 : 0.0;

            return new ClusterMetrics(totalPods, runningPods,
                    Math.max(0, Math.min(100, cpuUsage)),
                    Math.max(0, Math.min(100, memUsage)));
        } catch (Exception e) {
            log.warn("Failed to get cluster metrics for cluster {}: {}", clusterId, e.getMessage());
            return new ClusterMetrics(0, 0, 0.0, 0.0);
        }
    }

    private double parseCpu(String cpuStr) {
        if (cpuStr == null || cpuStr.isBlank()) return 0;
        try {
            if (cpuStr.endsWith("m")) {
                return Double.parseDouble(cpuStr.substring(0, cpuStr.length() - 1)) / 1000.0;
            }
            return Double.parseDouble(cpuStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double parseMemory(String memStr) {
        if (memStr == null || memStr.isBlank()) return 0;
        try {
            if (memStr.endsWith("Ki")) {
                return Double.parseDouble(memStr.substring(0, memStr.length() - 2)) * 1024;
            } else if (memStr.endsWith("Mi")) {
                return Double.parseDouble(memStr.substring(0, memStr.length() - 2)) * 1024 * 1024;
            } else if (memStr.endsWith("Gi")) {
                return Double.parseDouble(memStr.substring(0, memStr.length() - 2)) * 1024 * 1024 * 1024;
            }
            return Double.parseDouble(memStr);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Node toNodeDomain(io.fabric8.kubernetes.api.model.Node k8sNode) {
        var status = k8sNode.getStatus();
        var spec = k8sNode.getSpec();
        var metadata = k8sNode.getMetadata();

        // Determine node status from conditions
        NodeStatus nodeStatus = NodeStatus.UNKNOWN;
        if (status != null && status.getConditions() != null) {
            for (NodeCondition condition : status.getConditions()) {
                if ("Ready".equals(condition.getType())) {
                    nodeStatus = "True".equals(condition.getStatus())
                            ? NodeStatus.READY : NodeStatus.NOT_READY;
                    break;
                }
            }
        }

        // Extract roles from labels
        List<String> roles = new ArrayList<>();
        Map<String, String> labels = metadata != null && metadata.getLabels() != null
                ? metadata.getLabels() : Collections.emptyMap();
        for (Map.Entry<String, String> entry : labels.entrySet()) {
            if (entry.getKey().startsWith("node-role.kubernetes.io/")) {
                roles.add(entry.getKey().substring("node-role.kubernetes.io/".length()));
            }
        }

        // Node info
        String kubeletVersion = null;
        String osImage = null;
        String containerRuntime = null;
        if (status != null && status.getNodeInfo() != null) {
            kubeletVersion = status.getNodeInfo().getKubeletVersion();
            osImage = status.getNodeInfo().getOsImage();
            containerRuntime = status.getNodeInfo().getContainerRuntimeVersion();
        }

        // Resources
        NodeResources allocatable = extractResources(
                status != null ? status.getAllocatable() : null);
        NodeResources capacity = extractResources(
                status != null ? status.getCapacity() : null);

        return new Node(
                metadata != null ? metadata.getName() : "unknown",
                nodeStatus,
                roles,
                kubeletVersion,
                osImage,
                containerRuntime,
                allocatable,
                capacity,
                labels
        );
    }

    private NodeResources extractResources(Map<String, Quantity> resources) {
        if (resources == null) {
            return new NodeResources("0", "0", "0");
        }
        return new NodeResources(
                resources.containsKey("cpu") ? resources.get("cpu").toString() : "0",
                resources.containsKey("memory") ? resources.get("memory").toString() : "0",
                resources.containsKey("pods") ? resources.get("pods").toString() : "0"
        );
    }
}
