package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.AppRelease;

public interface InstallAppUseCase {

    record InstallCommand(
            String chartName,
            String chartVersion,
            String releaseName,
            Long clusterId,
            String namespace,
            String valuesOverride,
            Long installedBy
    ) {}

    AppRelease install(InstallCommand command);
}
