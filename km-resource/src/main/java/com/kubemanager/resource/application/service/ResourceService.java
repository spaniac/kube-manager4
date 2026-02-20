package com.kubemanager.resource.application.service;

import com.kubemanager.resource.application.port.in.*;
import com.kubemanager.resource.application.port.out.*;
import com.kubemanager.resource.domain.event.ResourceCreated;
import com.kubemanager.resource.domain.event.ResourceDeleted;
import com.kubemanager.resource.domain.event.ResourceUpdated;
import com.kubemanager.resource.domain.model.K8sResource;

import io.fabric8.kubernetes.client.KubernetesClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ResourceService implements ListResourcesUseCase, GetResourceUseCase,
        CreateResourceUseCase, UpdateResourceUseCase, DeleteResourceUseCase,
        ApplyYamlUseCase, DryRunUseCase, ScaleResourceUseCase {

    private final ClusterClientPort clusterClientPort;
    private final KubernetesResourcePort kubernetesResourcePort;
    private final ResourceEventPort resourceEventPort;

    @Override
    public List<K8sResource> listResources(ListResourcesCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        return kubernetesResourcePort.listResources(
                client, command.namespace(), command.resourceType(),
                command.labelSelector(), command.fieldSelector());
    }

    @Override
    public List<K8sResource> listNamespaces(String clusterId) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(clusterId);
        return kubernetesResourcePort.listNamespaces(client);
    }

    @Override
    public List<K8sResource> listClusterScopedResources(String clusterId, String resourceType) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(clusterId);
        return kubernetesResourcePort.listClusterScopedResources(client, resourceType);
    }

    @Override
    public K8sResource getResource(GetResourceCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        return kubernetesResourcePort.getResource(
                client, command.namespace(), command.resourceType(), command.name());
    }

    @Override
    public K8sResource createResource(CreateResourceCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        K8sResource created = kubernetesResourcePort.createResource(
                client, command.namespace(), command.resourceType(), command.manifest());
        resourceEventPort.publish(new ResourceCreated(
                command.clusterId(), command.namespace(),
                command.resourceType(), created.metadata().name()));
        return created;
    }

    @Override
    public K8sResource createNamespace(String clusterId, Map<String, Object> manifest) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(clusterId);
        K8sResource created = kubernetesResourcePort.createNamespace(client, manifest);
        resourceEventPort.publish(new ResourceCreated(
                clusterId, null, "namespaces", created.metadata().name()));
        return created;
    }

    @Override
    public K8sResource updateResource(UpdateResourceCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        K8sResource updated = kubernetesResourcePort.updateResource(
                client, command.namespace(), command.resourceType(),
                command.name(), command.manifest());
        resourceEventPort.publish(new ResourceUpdated(
                command.clusterId(), command.namespace(),
                command.resourceType(), command.name()));
        return updated;
    }

    @Override
    public void deleteResource(DeleteResourceCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        kubernetesResourcePort.deleteResource(
                client, command.namespace(), command.resourceType(), command.name());
        resourceEventPort.publish(new ResourceDeleted(
                command.clusterId(), command.namespace(),
                command.resourceType(), command.name()));
    }

    @Override
    public List<ApplyResult> applyYaml(ApplyYamlCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        var results = kubernetesResourcePort.applyYaml(client, command.yaml());
        return results.stream()
                .map(r -> new ApplyResult(r.kind(), r.name(), r.namespace(), r.action()))
                .toList();
    }

    @Override
    public List<DryRunResult> dryRun(DryRunCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        var results = kubernetesResourcePort.dryRunYaml(client, command.yaml());
        return results.stream()
                .map(r -> new DryRunResult(r.kind(), r.name(), r.namespace(), r.valid(), r.message()))
                .toList();
    }

    @Override
    public K8sResource scale(ScaleCommand command) {
        KubernetesClient client = clusterClientPort.getImpersonatedClient(command.clusterId());
        K8sResource scaled = kubernetesResourcePort.scale(
                client, command.namespace(), command.resourceType(),
                command.name(), command.replicas());
        resourceEventPort.publish(new ResourceUpdated(
                command.clusterId(), command.namespace(),
                command.resourceType(), command.name()));
        return scaled;
    }
}
