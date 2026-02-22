package com.kubemanager.workspace.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class WorkspaceCreated extends DomainEvent {

    private final Long workspaceId;
    private final String workspaceName;

    public WorkspaceCreated(Long workspaceId, String workspaceName) {
        super();
        this.workspaceId = workspaceId;
        this.workspaceName = workspaceName;
    }

    @Override
    public String getEventType() {
        return "WORKSPACE_CREATED";
    }

    public Long getWorkspaceId() { return workspaceId; }
    public String getWorkspaceName() { return workspaceName; }
}
