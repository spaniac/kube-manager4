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
