package com.kubemanager.edge.application.port.out;

import com.kubemanager.edge.domain.model.EdgeNodeMetadata;

import java.util.Optional;

public interface EdgeNodePersistencePort {

    EdgeNodeMetadata save(EdgeNodeMetadata metadata);

    Optional<EdgeNodeMetadata> findByClusterIdAndNodeName(Long clusterId, String nodeName);

    void deleteByClusterIdAndNodeName(Long clusterId, String nodeName);
}
