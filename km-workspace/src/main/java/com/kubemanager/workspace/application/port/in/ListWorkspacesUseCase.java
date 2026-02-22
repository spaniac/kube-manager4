package com.kubemanager.workspace.application.port.in;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.workspace.domain.model.Workspace;

public interface ListWorkspacesUseCase {

    PageResponse<Workspace> list(PageRequest pageRequest, Long userId);
}
