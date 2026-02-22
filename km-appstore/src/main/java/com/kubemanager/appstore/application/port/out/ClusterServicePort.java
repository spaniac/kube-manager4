package com.kubemanager.appstore.application.port.out;

public interface ClusterServicePort {

    boolean clusterExists(Long clusterId);
}
