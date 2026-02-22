package com.kubemanager.devops.application.port.out;

public interface ClusterServicePort {

    boolean clusterExists(Long clusterId);

    String getClusterApiUrl(Long clusterId);
}
