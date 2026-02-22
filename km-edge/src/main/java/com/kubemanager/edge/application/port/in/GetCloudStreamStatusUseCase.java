package com.kubemanager.edge.application.port.in;

public interface GetCloudStreamStatusUseCase {

    record CloudStreamStatus(
            boolean connected,
            String cloudCoreAddress,
            int connectedNodes,
            int totalNodes
    ) {}

    CloudStreamStatus getStatus(Long clusterId);
}
