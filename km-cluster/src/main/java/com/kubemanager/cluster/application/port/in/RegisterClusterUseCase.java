package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterConnectionType;
import com.kubemanager.cluster.domain.model.ClusterType;

import java.util.Map;

public interface RegisterClusterUseCase {

    record RegisterClusterCommand(
            String name,
            String displayName,
            String description,
            ClusterType type,
            ClusterConnectionType connectionType,
            String kubeconfig,
            Map<String, String> labels
    ) {}

    Cluster register(RegisterClusterCommand command);
}
