package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.AppRelease;

public interface UpgradeAppUseCase {

    record UpgradeCommand(
            String releaseName,
            String chartVersion,
            String valuesOverride,
            Long clusterId,
            String namespace
    ) {}

    AppRelease upgrade(UpgradeCommand command);
}
