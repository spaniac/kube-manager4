package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.AppRelease;

public interface HelmClientPort {

    AppRelease install(String releaseName, String chartName, String chartVersion,
                       Long clusterId, String namespace, String valuesOverride);

    AppRelease upgrade(String releaseName, String chartVersion,
                       Long clusterId, String namespace, String valuesOverride);

    void uninstall(String releaseName, Long clusterId, String namespace);
}
