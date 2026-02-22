package com.kubemanager.edge.application.port.in;

public interface RemoveEdgeNodeUseCase {

    void removeEdgeNode(Long clusterId, String nodeName);
}
