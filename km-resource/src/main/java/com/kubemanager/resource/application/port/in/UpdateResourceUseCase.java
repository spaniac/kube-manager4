package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.K8sResource;

import java.util.Map;

public interface UpdateResourceUseCase {

    record UpdateResourceCommand(
            String clusterId,
            String namespace,
            String resourceType,
            String name,
            Map<String, Object> manifest
    ) {}

    K8sResource updateResource(UpdateResourceCommand command);
}
