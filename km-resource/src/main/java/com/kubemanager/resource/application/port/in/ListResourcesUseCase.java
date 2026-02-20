package com.kubemanager.resource.application.port.in;

import com.kubemanager.resource.domain.model.K8sResource;

import java.util.List;
import java.util.Map;

public interface ListResourcesUseCase {

    record ListResourcesCommand(
            String clusterId,
            String namespace,
            String resourceType,
            String labelSelector,
            String fieldSelector
    ) {}

    List<K8sResource> listResources(ListResourcesCommand command);

    List<K8sResource> listNamespaces(String clusterId);

    List<K8sResource> listClusterScopedResources(String clusterId, String resourceType);
}
