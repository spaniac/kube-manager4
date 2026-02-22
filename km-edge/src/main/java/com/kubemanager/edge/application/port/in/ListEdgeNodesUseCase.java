package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeNode;

import java.util.List;

public interface ListEdgeNodesUseCase {

    List<EdgeNode> listEdgeNodes(Long clusterId);
}
