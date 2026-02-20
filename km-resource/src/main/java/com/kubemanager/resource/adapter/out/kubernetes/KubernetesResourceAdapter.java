package com.kubemanager.resource.adapter.out.kubernetes;

import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.kubernetes.exception.KubernetesExceptionMapper;
import com.kubemanager.resource.application.port.out.KubernetesResourcePort;
import com.kubemanager.resource.domain.exception.ResourceErrorCode;
import com.kubemanager.resource.domain.model.K8sMetadata;
import com.kubemanager.resource.domain.model.K8sResource;
import com.kubemanager.resource.domain.model.ResourceType;

import io.fabric8.kubernetes.api.model.GenericKubernetesResource;
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceList;
import io.fabric8.kubernetes.api.model.HasMetadata;
import io.fabric8.kubernetes.api.model.Namespace;
import io.fabric8.kubernetes.api.model.NamespaceBuilder;
import io.fabric8.kubernetes.api.model.ObjectMeta;
import io.fabric8.kubernetes.api.model.StatusDetails;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientException;
import io.fabric8.kubernetes.client.dsl.Resource;
import io.fabric8.kubernetes.client.dsl.base.ResourceDefinitionContext;
import io.fabric8.kubernetes.client.utils.Serialization;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubernetesResourceAdapter implements KubernetesResourcePort {

    private final KubernetesExceptionMapper exceptionMapper;

    @Override
    public List<K8sResource> listResources(KubernetesClient client, String namespace,
                                            String resourceType, String labelSelector,
                                            String fieldSelector) {
        try {
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);
            var operation = client.genericKubernetesResources(context)
                    .inNamespace(namespace);

            GenericKubernetesResourceList list;
            if (labelSelector != null && !labelSelector.isBlank()) {
                list = operation.withLabelSelector(labelSelector).list();
            } else {
                list = operation.list();
            }
            return list.getItems().stream()
                    .map(this::toK8sResource)
                    .toList();
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public List<K8sResource> listClusterScopedResources(KubernetesClient client, String resourceType) {
        try {
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);
            GenericKubernetesResourceList list = client.genericKubernetesResources(context).list();
            return list.getItems().stream()
                    .map(this::toK8sResource)
                    .toList();
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public List<K8sResource> listNamespaces(KubernetesClient client) {
        try {
            return client.namespaces().list().getItems().stream()
                    .map(ns -> toK8sResourceFromHasMetadata(ns, "v1", "Namespace"))
                    .toList();
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public K8sResource getResource(KubernetesClient client, String namespace,
                                    String resourceType, String name) {
        try {
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);
            GenericKubernetesResource resource = client.genericKubernetesResources(context)
                    .inNamespace(namespace)
                    .withName(name)
                    .get();

            if (resource == null) {
                throw new KmException(ResourceErrorCode.RESOURCE_NOT_FOUND);
            }
            return toK8sResource(resource);
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public K8sResource createResource(KubernetesClient client, String namespace,
                                       String resourceType, Map<String, Object> manifest) {
        try {
            ResourceType type = ResourceType.fromPathName(resourceType);
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);

            GenericKubernetesResource resource = new GenericKubernetesResource();
            resource.setApiVersion(type.getApiVersion());
            resource.setKind(type.getKind());
            resource.setAdditionalProperties(manifest);

            // Ensure metadata is set
            @SuppressWarnings("unchecked")
            Map<String, Object> metadataMap = (Map<String, Object>) manifest.get("metadata");
            if (metadataMap != null) {
                ObjectMeta meta = new ObjectMeta();
                meta.setName((String) metadataMap.get("name"));
                meta.setNamespace(namespace);
                resource.setMetadata(meta);
            }

            GenericKubernetesResource created = client.genericKubernetesResources(context)
                    .inNamespace(namespace)
                    .resource(resource)
                    .create();
            return toK8sResource(created);
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public K8sResource createNamespace(KubernetesClient client, Map<String, Object> manifest) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> metadataMap = (Map<String, Object>) manifest.get("metadata");
            String name = metadataMap != null ? (String) metadataMap.get("name") : null;

            Namespace ns = new NamespaceBuilder()
                    .withNewMetadata()
                    .withName(name)
                    .endMetadata()
                    .build();

            Namespace created = client.namespaces().resource(ns).create();
            return toK8sResourceFromHasMetadata(created, "v1", "Namespace");
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public K8sResource updateResource(KubernetesClient client, String namespace,
                                       String resourceType, String name,
                                       Map<String, Object> manifest) {
        try {
            ResourceType type = ResourceType.fromPathName(resourceType);
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);

            GenericKubernetesResource resource = new GenericKubernetesResource();
            resource.setApiVersion(type.getApiVersion());
            resource.setKind(type.getKind());
            resource.setAdditionalProperties(manifest);

            @SuppressWarnings("unchecked")
            Map<String, Object> metadataMap = (Map<String, Object>) manifest.get("metadata");
            if (metadataMap != null) {
                ObjectMeta meta = new ObjectMeta();
                meta.setName(name);
                meta.setNamespace(namespace);
                if (metadataMap.get("resourceVersion") != null) {
                    meta.setResourceVersion((String) metadataMap.get("resourceVersion"));
                }
                resource.setMetadata(meta);
            }

            GenericKubernetesResource updated = client.genericKubernetesResources(context)
                    .inNamespace(namespace)
                    .resource(resource)
                    .update();
            return toK8sResource(updated);
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public void deleteResource(KubernetesClient client, String namespace,
                                String resourceType, String name) {
        try {
            ResourceDefinitionContext context = buildResourceDefinitionContext(resourceType);
            List<StatusDetails> result = client.genericKubernetesResources(context)
                    .inNamespace(namespace)
                    .withName(name)
                    .delete();

            if (result.isEmpty()) {
                throw new KmException(ResourceErrorCode.RESOURCE_NOT_FOUND);
            }
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    @Override
    public List<ApplyResultRecord> applyYaml(KubernetesClient client, String yaml) {
        try {
            List<ApplyResultRecord> results = new ArrayList<>();
            var inputStream = new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8));
            List<HasMetadata> resources = client.load(inputStream).items();

            for (HasMetadata resource : resources) {
                HasMetadata applied = client.resource(resource).serverSideApply();
                String action = "configured";
                results.add(new ApplyResultRecord(
                        applied.getKind(),
                        applied.getMetadata().getName(),
                        applied.getMetadata().getNamespace(),
                        action));
            }
            return results;
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        } catch (Exception e) {
            throw new KmException(ResourceErrorCode.INVALID_YAML_FORMAT, e);
        }
    }

    @Override
    public List<DryRunResultRecord> dryRunYaml(KubernetesClient client, String yaml) {
        try {
            List<DryRunResultRecord> results = new ArrayList<>();
            var inputStream = new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8));
            List<HasMetadata> resources = client.load(inputStream).items();

            for (HasMetadata resource : resources) {
                try {
                    client.resource(resource).dryRun().serverSideApply();
                    results.add(new DryRunResultRecord(
                            resource.getKind(),
                            resource.getMetadata().getName(),
                            resource.getMetadata().getNamespace(),
                            true,
                            "Validation passed"));
                } catch (KubernetesClientException ex) {
                    results.add(new DryRunResultRecord(
                            resource.getKind(),
                            resource.getMetadata().getName(),
                            resource.getMetadata().getNamespace(),
                            false,
                            ex.getMessage()));
                }
            }
            return results;
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        } catch (Exception e) {
            throw new KmException(ResourceErrorCode.INVALID_YAML_FORMAT, e);
        }
    }

    @Override
    public K8sResource scale(KubernetesClient client, String namespace,
                              String resourceType, String name, int replicas) {
        try {
            return switch (resourceType) {
                case "deployments" -> {
                    var scaled = client.apps().deployments()
                            .inNamespace(namespace).withName(name)
                            .scale(replicas);
                    yield toK8sResourceFromHasMetadata(scaled, "apps/v1", "Deployment");
                }
                case "statefulsets" -> {
                    var scaled = client.apps().statefulSets()
                            .inNamespace(namespace).withName(name)
                            .scale(replicas);
                    yield toK8sResourceFromHasMetadata(scaled, "apps/v1", "StatefulSet");
                }
                default -> throw new KmException(ResourceErrorCode.K8S_VALIDATION_FAILED);
            };
        } catch (KubernetesClientException e) {
            throw exceptionMapper.map(e);
        }
    }

    // --- Helper methods ---

    private ResourceDefinitionContext buildResourceDefinitionContext(String resourceType) {
        ResourceType type = ResourceType.fromPathName(resourceType);
        var builder = new ResourceDefinitionContext.Builder()
                .withGroup(type.getGroup())
                .withVersion(type.getVersion())
                .withPlural(type.getPlural())
                .withKind(type.getKind())
                .withNamespaced(type.isNamespaceScoped());
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private K8sResource toK8sResource(GenericKubernetesResource generic) {
        ObjectMeta meta = generic.getMetadata();
        Map<String, Object> additionalProps = generic.getAdditionalProperties();

        K8sMetadata metadata = new K8sMetadata(
                meta.getName(),
                meta.getNamespace(),
                meta.getUid(),
                meta.getResourceVersion(),
                meta.getCreationTimestamp() != null ? Instant.parse(meta.getCreationTimestamp()) : null,
                meta.getLabels() != null ? meta.getLabels() : Collections.emptyMap(),
                meta.getAnnotations() != null ? meta.getAnnotations() : Collections.emptyMap()
        );

        Map<String, Object> spec = additionalProps.containsKey("spec")
                ? (Map<String, Object>) additionalProps.get("spec") : Collections.emptyMap();
        Map<String, Object> status = additionalProps.containsKey("status")
                ? (Map<String, Object>) additionalProps.get("status") : Collections.emptyMap();

        // Build raw representation
        Map<String, Object> raw = Serialization.jsonMapper().convertValue(generic, Map.class);

        return new K8sResource(
                generic.getApiVersion(),
                generic.getKind(),
                metadata,
                spec,
                status,
                raw
        );
    }

    @SuppressWarnings("unchecked")
    private K8sResource toK8sResourceFromHasMetadata(HasMetadata hasMetadata,
                                                       String apiVersion, String kind) {
        ObjectMeta meta = hasMetadata.getMetadata();
        K8sMetadata metadata = new K8sMetadata(
                meta.getName(),
                meta.getNamespace(),
                meta.getUid(),
                meta.getResourceVersion(),
                meta.getCreationTimestamp() != null ? Instant.parse(meta.getCreationTimestamp()) : null,
                meta.getLabels() != null ? meta.getLabels() : Collections.emptyMap(),
                meta.getAnnotations() != null ? meta.getAnnotations() : Collections.emptyMap()
        );

        Map<String, Object> raw = Serialization.jsonMapper().convertValue(hasMetadata, Map.class);
        Map<String, Object> spec = raw.containsKey("spec")
                ? (Map<String, Object>) raw.get("spec") : Collections.emptyMap();
        Map<String, Object> status = raw.containsKey("status")
                ? (Map<String, Object>) raw.get("status") : Collections.emptyMap();

        return new K8sResource(apiVersion, kind, metadata, spec, status, raw);
    }
}
