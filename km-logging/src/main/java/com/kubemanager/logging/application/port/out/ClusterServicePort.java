package com.kubemanager.logging.application.port.out;

import java.util.Optional;

public interface ClusterServicePort {

    Optional<ClusterInfo> getCluster(Long clusterId);

    record ClusterInfo(
            Long id,
            String name,
            String kubeconfig
    ) {}
}
