package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.K8sResource;

public interface ScaleResourceUseCase {

    record ScaleCommand(
            String clusterId,
            String namespace,
            String resourceType,
            String name,
            int replicas
    ) {}

    K8sResource scale(ScaleCommand command);
}
