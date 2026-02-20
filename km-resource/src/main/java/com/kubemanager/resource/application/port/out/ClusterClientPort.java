package com.kubemanager.resource.application.port.out;

import io.fabric8.kubernetes.client.KubernetesClient;

public interface ClusterClientPort {

    /**
     * Returns an impersonated KubernetesClient for the given cluster,
     * applying the current user's identity for K8s RBAC.
     */
    KubernetesClient getImpersonatedClient(String clusterId);
}
