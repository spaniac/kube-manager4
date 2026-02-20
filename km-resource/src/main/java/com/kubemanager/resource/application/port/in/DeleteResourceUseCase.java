package com.kubemanager.resource.application.port.in;

public interface DeleteResourceUseCase {

    record DeleteResourceCommand(
            String clusterId,
            String namespace,
            String resourceType,
            String name
    ) {}

    void deleteResource(DeleteResourceCommand command);
}
