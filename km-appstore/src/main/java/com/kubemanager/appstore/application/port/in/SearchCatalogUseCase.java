package com.kubemanager.appstore.application.port.in;

import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;

public interface SearchCatalogUseCase {

    PageResponse<AppTemplate> search(PageRequest pageRequest, String category, Long repoId);
}
