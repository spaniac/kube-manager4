package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;

import java.util.List;

public interface GetAppDetailUseCase {

    AppTemplate getById(Long appId);

    List<AppVersion> getVersions(Long appId);

    AppVersion getVersion(Long appId, String version);
}
