package com.kubemanager.resource.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@RequiredArgsConstructor
public enum ResourceType {

    // Core v1
    PODS("pods", "", "v1", "Pod", true),
    SERVICES("services", "", "v1", "Service", true),
    CONFIGMAPS("configmaps", "", "v1", "ConfigMap", true),
    SECRETS("secrets", "", "v1", "Secret", true),
    PERSISTENT_VOLUME_CLAIMS("persistent-volume-claims", "", "v1", "PersistentVolumeClaim", true),
    EVENTS("events", "", "v1", "Event", true),
    SERVICE_ACCOUNTS("service-accounts", "", "v1", "ServiceAccount", true),
    RESOURCE_QUOTAS("resource-quotas", "", "v1", "ResourceQuota", true),
    LIMIT_RANGES("limit-ranges", "", "v1", "LimitRange", true),
    NAMESPACES("namespaces", "", "v1", "Namespace", false),

    // Apps v1
    DEPLOYMENTS("deployments", "apps", "v1", "Deployment", true),
    STATEFULSETS("statefulsets", "apps", "v1", "StatefulSet", true),
    DAEMONSETS("daemonsets", "apps", "v1", "DaemonSet", true),

    // Batch v1
    JOBS("jobs", "batch", "v1", "Job", true),
    CRONJOBS("cronjobs", "batch", "v1", "CronJob", true),

    // Networking v1
    INGRESSES("ingresses", "networking.k8s.io", "v1", "Ingress", true),
    NETWORK_POLICIES("network-policies", "networking.k8s.io", "v1", "NetworkPolicy", true),

    // Cluster-scoped
    PERSISTENT_VOLUMES("persistent-volumes", "", "v1", "PersistentVolume", false),
    STORAGE_CLASSES("storage-classes", "storage.k8s.io", "v1", "StorageClass", false),
    CLUSTER_ROLES("cluster-roles", "rbac.authorization.k8s.io", "v1", "ClusterRole", false);

    private final String pathName;
    private final String group;
    private final String version;
    private final String kind;
    private final boolean namespaceScoped;

    private static final Map<String, ResourceType> BY_PATH_NAME = Stream.of(values())
            .collect(Collectors.toMap(ResourceType::getPathName, Function.identity()));

    public static ResourceType fromPathName(String pathName) {
        ResourceType type = BY_PATH_NAME.get(pathName);
        if (type == null) {
            throw new IllegalArgumentException("Unsupported resource type: " + pathName);
        }
        return type;
    }

    public String getApiVersion() {
        return group.isEmpty() ? version : group + "/" + version;
    }

    /**
     * Returns the plural resource name used in the K8s API path.
     * Converts path names like "persistent-volume-claims" to "persistentvolumeclaims".
     */
    public String getPlural() {
        return pathName.replace("-", "");
    }
}
