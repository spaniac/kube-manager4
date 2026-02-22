package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeNode;

public interface GetEdgeNodeDetailUseCase {

    EdgeNode getEdgeNodeDetail(Long clusterId, String nodeName);
}
