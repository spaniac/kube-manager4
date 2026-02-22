package com.kubemanager.cluster.application.port.in;

public interface GetClusterKubeconfigUseCase {

    /**
     * Returns the decrypted kubeconfig for a given cluster.
     * Used internally by other services (e.g., km-resource) to register K8s clients.
     */
    String getKubeconfig(Long clusterId);

    record ClusterKubeconfigInfo(
            Long clusterId,
            String clusterName,
            String status,
            String kubeconfig
    ) {}

    /**
     * Returns kubeconfig info for all active (non-deleted) clusters.
     */
    java.util.List<ClusterKubeconfigInfo> getAllActiveKubeconfigs();
}
