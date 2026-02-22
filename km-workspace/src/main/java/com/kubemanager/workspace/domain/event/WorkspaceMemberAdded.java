package com.kubemanager.workspace.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class WorkspaceMemberAdded extends DomainEvent {

    private final Long workspaceId;
    private final Long userId;

    public WorkspaceMemberAdded(Long workspaceId, Long userId) {
        super();
        this.workspaceId = workspaceId;
        this.userId = userId;
    }

    @Override
    public String getEventType() {
        return "WORKSPACE_MEMBER_ADDED";
    }

    public Long getWorkspaceId() { return workspaceId; }
    public Long getUserId() { return userId; }
}
