package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.Workspace;

public interface GetWorkspaceUseCase {

    Workspace getById(Long id);
}
