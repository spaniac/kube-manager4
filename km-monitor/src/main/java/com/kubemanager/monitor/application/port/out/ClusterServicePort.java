package com.kubemanager.monitor.application.port.out;

public interface ClusterServicePort {

    boolean clusterExists(Long clusterId);
}
