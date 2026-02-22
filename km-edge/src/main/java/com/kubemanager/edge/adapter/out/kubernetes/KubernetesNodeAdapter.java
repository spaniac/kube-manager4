package com.kubemanager.edge.adapter.out.kubernetes;

import com.kubemanager.edge.application.port.out.KubernetesNodePort;
import com.kubemanager.edge.domain.model.EdgeNode;
import com.kubemanager.edge.domain.model.EdgeNodeSpec;
import com.kubemanager.edge.domain.model.EdgeNodeStatus;
import com.kubemanager.edge.domain.model.NodeResources;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import io.fabric8.kubernetes.api.model.Node;
import io.fabric8.kubernetes.api.model.NodeCondition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesNodeAdapter implements KubernetesNodePort {

    private static final String EDGE_NODE_LABEL = "node-role.kubernetes.io/edge";

    private final ClusterClientRegistry clusterClientRegistry;

    @Override
    public List<EdgeNode> listEdgeNodes(Long clusterId) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var nodes = client.nodes()
                .withLabel(EDGE_NODE_LABEL)
                .list()
                .getItems();

        return nodes.stream().map(this::toEdgeNode).toList();
    }

    @Override
    public Optional<EdgeNode> getEdgeNode(Long clusterId, String nodeName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var node = client.nodes().withName(nodeName).get();
        if (node == null || !hasEdgeLabel(node)) {
            return Optional.empty();
        }
        return Optional.of(toEdgeNode(node));
    }

    @Override
    public void deleteNode(Long clusterId, String nodeName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        client.nodes().withName(nodeName).delete();
        log.info("K8s node deleted: {}", nodeName);
    }

    private EdgeNode toEdgeNode(Node node) {
        var metadata = node.getMetadata();
        var nodeInfo = node.getStatus() != null ? node.getStatus().getNodeInfo() : null;
        var labels = metadata.getLabels() != null ? metadata.getLabels() : Collections.<String, String>emptyMap();

        EdgeNodeStatus status = determineStatus(node);
        Instant lastHeartbeat = determineLastHeartbeat(node);

        var spec = new EdgeNodeSpec(
                nodeInfo != null ? nodeInfo.getArchitecture() : null,
                nodeInfo != null ? nodeInfo.getOperatingSystem() : null,
                labels.get("topology.kubernetes.io/region"),
                labels.get("topology.kubernetes.io/zone")
        );

        var allocatable = toResources(
                node.getStatus() != null ? node.getStatus().getAllocatable() : null);
        var capacity = toResources(
                node.getStatus() != null ? node.getStatus().getCapacity() : null);

        return new EdgeNode(
                metadata.getName(),
                metadata.getUid(),
                status,
                nodeInfo != null ? nodeInfo.getKubeletVersion() : null,
                nodeInfo != null ? nodeInfo.getKubeletVersion() : null,
                spec,
                allocatable,
                capacity,
                lastHeartbeat,
                labels,
                null
        );
    }

    private EdgeNodeStatus determineStatus(Node node) {
        if (node.getStatus() == null || node.getStatus().getConditions() == null) {
            return new EdgeNodeStatus.Unknown();
        }
        for (NodeCondition condition : node.getStatus().getConditions()) {
            if ("Ready".equals(condition.getType())) {
                if ("True".equals(condition.getStatus())) {
                    Instant since = condition.getLastTransitionTime() != null
                            ? Instant.parse(condition.getLastTransitionTime()) : Instant.now();
                    return new EdgeNodeStatus.Online(since);
                } else {
                    Instant since = condition.getLastTransitionTime() != null
                            ? Instant.parse(condition.getLastTransitionTime()) : Instant.now();
                    return new EdgeNodeStatus.Offline(since, condition.getReason());
                }
            }
        }
        return new EdgeNodeStatus.Unknown();
    }

    private Instant determineLastHeartbeat(Node node) {
        if (node.getStatus() == null || node.getStatus().getConditions() == null) {
            return null;
        }
        for (NodeCondition condition : node.getStatus().getConditions()) {
            if ("Ready".equals(condition.getType()) && condition.getLastHeartbeatTime() != null) {
                return Instant.parse(condition.getLastHeartbeatTime());
            }
        }
        return null;
    }

    private NodeResources toResources(Map<String, io.fabric8.kubernetes.api.model.Quantity> resources) {
        if (resources == null) return null;
        return new NodeResources(
                resources.containsKey("cpu") ? resources.get("cpu").toString() : null,
                resources.containsKey("memory") ? resources.get("memory").toString() : null,
                resources.containsKey("pods") ? resources.get("pods").toString() : null
        );
    }

    private boolean hasEdgeLabel(Node node) {
        return node.getMetadata() != null
                && node.getMetadata().getLabels() != null
                && node.getMetadata().getLabels().containsKey(EDGE_NODE_LABEL);
    }
}
