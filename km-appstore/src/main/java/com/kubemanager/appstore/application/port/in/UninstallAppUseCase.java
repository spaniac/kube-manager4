package com.kubemanager.appstore.application.port.in;

public interface UninstallAppUseCase {

    void uninstall(String releaseName, Long clusterId, String namespace);
}
