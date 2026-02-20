package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.K8sResource;

import java.util.Map;

public interface CreateResourceUseCase {

    record CreateResourceCommand(
            String clusterId,
            String namespace,
            String resourceType,
            Map<String, Object> manifest
    ) {}

    K8sResource createResource(CreateResourceCommand command);

    K8sResource createNamespace(String clusterId, Map<String, Object> manifest);
}
