package com.kubemanager.cluster.application.port.in;

import com.kubemanager.cluster.domain.model.Cluster;

public interface HealthCheckUseCase {

    Cluster checkHealth(Long clusterId);

    void checkAllClusters();
}
