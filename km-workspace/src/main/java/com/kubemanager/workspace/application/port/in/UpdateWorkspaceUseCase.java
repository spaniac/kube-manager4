package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.Workspace;

public interface UpdateWorkspaceUseCase {

    record UpdateWorkspaceCommand(
            Long id,
            String displayName,
            String description
    ) {}

    Workspace update(UpdateWorkspaceCommand command);
}
