package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.GetCloudStreamStatusUseCase;
import com.kubemanager.edge.application.port.in.GetEdgeNodeDetailUseCase;
import com.kubemanager.edge.application.port.in.ListEdgeNodesUseCase;
import com.kubemanager.edge.application.port.in.OnboardEdgeNodeUseCase;
import com.kubemanager.edge.application.port.in.RemoveEdgeNodeUseCase;
import com.kubemanager.edge.application.port.out.CloudCorePort;
import com.kubemanager.edge.application.port.out.EdgeEventPort;
import com.kubemanager.edge.application.port.out.EdgeNodePersistencePort;
import com.kubemanager.edge.application.port.out.KubernetesNodePort;
import com.kubemanager.edge.domain.event.EdgeNodeOnboarded;
import com.kubemanager.edge.domain.event.EdgeNodeRemoved;
import com.kubemanager.edge.domain.exception.EdgeErrorCode;
import com.kubemanager.edge.domain.model.EdgeNode;
import com.kubemanager.edge.domain.model.EdgeNodeMetadata;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class EdgeNodeService implements ListEdgeNodesUseCase, GetEdgeNodeDetailUseCase,
        OnboardEdgeNodeUseCase, RemoveEdgeNodeUseCase, GetCloudStreamStatusUseCase {

    private final KubernetesNodePort kubernetesNodePort;
    private final EdgeNodePersistencePort edgeNodePersistencePort;
    private final CloudCorePort cloudCorePort;
    private final EdgeEventPort edgeEventPort;

    @Override
    @Transactional(readOnly = true)
    public List<EdgeNode> listEdgeNodes(Long clusterId) {
        var nodes = kubernetesNodePort.listEdgeNodes(clusterId);
        return nodes.stream().map(node -> enrichWithMetadata(node, clusterId)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EdgeNode getEdgeNodeDetail(Long clusterId, String nodeName) {
        return kubernetesNodePort.getEdgeNode(clusterId, nodeName)
                .map(node -> enrichWithMetadata(node, clusterId))
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.EDGE_NODE_NOT_FOUND));
    }

    @Override
    @Transactional
    public OnboardResult onboard(OnboardCommand command) {
        String nodeName = command.nodeName() != null ? command.nodeName()
                : "edge-node-" + UUID.randomUUID().toString().substring(0, 8);

        var token = cloudCorePort.generateToken(command.clusterId());

        var metadata = new EdgeNodeMetadata(
                null,
                nodeName,
                command.clusterId(),
                command.region(),
                command.location(),
                null,
                Collections.emptyList(),
                Instant.now(),
                Instant.now()
        );
        edgeNodePersistencePort.save(metadata);

        String installCommand = String.format(
                "keadm join --cloudcore-ipport=%s --token=%s",
                token.cloudCoreAddress(), token.token());

        edgeEventPort.publish(new EdgeNodeOnboarded(nodeName, command.clusterId(), command.region()));
        log.info("Edge node onboarded: name={}, clusterId={}", nodeName, command.clusterId());

        return new OnboardResult(
                token.token(),
                token.expiresAt(),
                token.cloudCoreAddress(),
                installCommand,
                nodeName
        );
    }

    @Override
    @Transactional
    public void removeEdgeNode(Long clusterId, String nodeName) {
        kubernetesNodePort.getEdgeNode(clusterId, nodeName)
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.EDGE_NODE_NOT_FOUND));

        kubernetesNodePort.deleteNode(clusterId, nodeName);
        edgeNodePersistencePort.deleteByClusterIdAndNodeName(clusterId, nodeName);

        edgeEventPort.publish(new EdgeNodeRemoved(nodeName, clusterId));
        log.info("Edge node removed: name={}, clusterId={}", nodeName, clusterId);
    }

    @Override
    @Transactional(readOnly = true)
    public CloudStreamStatus getStatus(Long clusterId) {
        var status = cloudCorePort.getCloudStreamStatus(clusterId);
        return new CloudStreamStatus(
                status.connected(),
                status.cloudCoreAddress(),
                status.connectedNodes(),
                status.totalNodes()
        );
    }

    private EdgeNode enrichWithMetadata(EdgeNode node, Long clusterId) {
        var metadataOpt = edgeNodePersistencePort.findByClusterIdAndNodeName(clusterId, node.name());
        return metadataOpt.map(meta -> new EdgeNode(
                node.name(),
                node.uid(),
                node.status(),
                node.edgeCoreVersion(),
                node.kubeletVersion(),
                node.spec(),
                node.allocatable(),
                node.capacity(),
                node.lastHeartbeat(),
                node.labels(),
                meta
        )).orElse(node);
    }
}
