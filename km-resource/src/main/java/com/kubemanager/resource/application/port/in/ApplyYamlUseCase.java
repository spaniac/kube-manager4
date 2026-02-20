package com.kubemanager.resource.application.port.in;

import java.util.List;

public interface ApplyYamlUseCase {

    record ApplyYamlCommand(
            String clusterId,
            String yaml
    ) {}

    record ApplyResult(
            String kind,
            String name,
            String namespace,
            String action
    ) {}

    List<ApplyResult> applyYaml(ApplyYamlCommand command);
}
