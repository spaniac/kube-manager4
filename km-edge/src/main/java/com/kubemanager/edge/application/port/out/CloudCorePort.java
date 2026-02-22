package com.kubemanager.edge.application.port.out;

import java.time.Instant;

public interface CloudCorePort {

    record OnboardingToken(String token, Instant expiresAt, String cloudCoreAddress) {}

    record CloudStreamStatus(boolean connected, String cloudCoreAddress,
                              int connectedNodes, int totalNodes) {}

    OnboardingToken generateToken(Long clusterId);

    CloudStreamStatus getCloudStreamStatus(Long clusterId);
}
