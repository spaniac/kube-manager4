package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Node;

import java.util.List;

public interface ListNodesUseCase {

    List<Node> listNodes(Long clusterId);

    Node getNode(Long clusterId, String nodeName);
}
