package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Cluster;

public interface GetClusterUseCase {

    Cluster getById(Long clusterId);
}
