package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.in.ListNodesUseCase;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.domain.exception.ClusterErrorCode;
import com.kubemanager.cluster.domain.model.Node;
import com.kubemanager.common.core.exception.NotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NodeService implements ListNodesUseCase {

    private final ClusterPersistencePort persistencePort;
    private final ClusterKubernetesPort kubernetesPort;

    @Override
    @Transactional(readOnly = true)
    public List<Node> listNodes(Long clusterId) {
        validateClusterExists(clusterId);
        return kubernetesPort.listNodes(String.valueOf(clusterId));
    }

    @Override
    @Transactional(readOnly = true)
    public Node getNode(Long clusterId, String nodeName) {
        validateClusterExists(clusterId);
        return kubernetesPort.getNode(String.valueOf(clusterId), nodeName);
    }

    private void validateClusterExists(Long clusterId) {
        persistencePort.findById(clusterId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new NotFoundException(ClusterErrorCode.CLUSTER_NOT_FOUND));
    }
}
