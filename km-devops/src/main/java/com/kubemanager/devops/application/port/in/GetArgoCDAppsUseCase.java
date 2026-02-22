package com.kubemanager.devops.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.ArgoCDApplication;

public interface GetArgoCDAppsUseCase {

    PageResponse<ArgoCDApplication> list(PageRequest pageRequest, Long workspaceId);

    ArgoCDApplication getByName(String appName);
}
