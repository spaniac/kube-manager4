package com.kubemanager.devops.application.port.in;

import com.kubemanager.devops.domain.model.ArgoCDApplication;

public interface SyncArgoCDAppUseCase {

    ArgoCDApplication sync(String appName);
}
