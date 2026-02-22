package com.kubemanager.edge.application.port.in;

public interface OnboardEdgeNodeUseCase {

    record OnboardCommand(
            Long clusterId,
            String nodeName,
            String region,
            String location,
            java.util.Map<String, String> labels
    ) {}

    record OnboardResult(
            String token,
            java.time.Instant expiresAt,
            String cloudCoreAddress,
            String installCommand,
            String nodeName
    ) {}

    OnboardResult onboard(OnboardCommand command);
}
