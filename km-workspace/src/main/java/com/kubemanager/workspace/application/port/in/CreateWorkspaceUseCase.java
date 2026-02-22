package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.Workspace;

public interface CreateWorkspaceUseCase {

    record CreateWorkspaceCommand(
            String name,
            String displayName,
            String description,
            Long ownerId
    ) {}

    Workspace create(CreateWorkspaceCommand command);
}
