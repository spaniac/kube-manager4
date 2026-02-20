package com.kubemanager.resource.application.port.out;

import com.kubemanager.resource.domain.model.K8sResource;
import io.fabric8.kubernetes.client.KubernetesClient;

import java.util.List;
import java.util.Map;

public interface KubernetesResourcePort {

    List<K8sResource> listResources(KubernetesClient client, String namespace, String resourceType,
                                     String labelSelector, String fieldSelector);

    List<K8sResource> listClusterScopedResources(KubernetesClient client, String resourceType);

    List<K8sResource> listNamespaces(KubernetesClient client);

    K8sResource getResource(KubernetesClient client, String namespace, String resourceType, String name);

    K8sResource createResource(KubernetesClient client, String namespace, String resourceType,
                                Map<String, Object> manifest);

    K8sResource createNamespace(KubernetesClient client, Map<String, Object> manifest);

    K8sResource updateResource(KubernetesClient client, String namespace, String resourceType,
                                String name, Map<String, Object> manifest);

    void deleteResource(KubernetesClient client, String namespace, String resourceType, String name);

    List<ApplyResultRecord> applyYaml(KubernetesClient client, String yaml);

    List<DryRunResultRecord> dryRunYaml(KubernetesClient client, String yaml);

    K8sResource scale(KubernetesClient client, String namespace, String resourceType,
                       String name, int replicas);

    record ApplyResultRecord(String kind, String name, String namespace, String action) {}

    record DryRunResultRecord(String kind, String name, String namespace, boolean valid, String message) {}
}
