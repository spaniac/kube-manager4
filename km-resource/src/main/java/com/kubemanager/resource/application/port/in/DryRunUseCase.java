package com.kubemanager.resource.application.port.in;

import java.util.List;

public interface DryRunUseCase {

    record DryRunCommand(
            String clusterId,
            String yaml
    ) {}

    record DryRunResult(
            String kind,
            String name,
            String namespace,
            boolean valid,
            String message
    ) {}

    List<DryRunResult> dryRun(DryRunCommand command);
}
