package com.kubemanager.workspace.application.port.out;

public interface ClusterServicePort {

    boolean clusterExists(Long clusterId);
}
