package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

public interface ListReleasesUseCase {

    PageResponse<AppRelease> list(PageRequest pageRequest, Long clusterId, String namespace);

    AppRelease getByName(String releaseName, Long clusterId, String namespace);
}
