package com.kubemanager.edge.application.port.out;

import com.kubemanager.edge.domain.model.EdgeNode;

import java.util.List;
import java.util.Optional;

public interface KubernetesNodePort {

    List<EdgeNode> listEdgeNodes(Long clusterId);

    Optional<EdgeNode> getEdgeNode(Long clusterId, String nodeName);

    void deleteNode(Long clusterId, String nodeName);
}
