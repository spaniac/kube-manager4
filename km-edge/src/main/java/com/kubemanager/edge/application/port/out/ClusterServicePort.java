package com.kubemanager.edge.application.port.out;

public interface ClusterServicePort {

    boolean clusterExists(Long clusterId);
}
