package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Cluster;

import java.util.Map;

public interface UpdateClusterUseCase {

    record UpdateClusterCommand(
            Long clusterId,
            String displayName,
            String description,
            Map<String, String> labels
    ) {}

    Cluster update(UpdateClusterCommand command);
}
