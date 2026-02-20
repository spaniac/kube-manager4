package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.K8sResource;

public interface GetResourceUseCase {

    record GetResourceCommand(
            String clusterId,
            String namespace,
            String resourceType,
            String name
    ) {}

    K8sResource getResource(GetResourceCommand command);
}
