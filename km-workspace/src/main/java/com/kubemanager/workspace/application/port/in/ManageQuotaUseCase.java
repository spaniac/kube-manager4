package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.WorkspaceQuota;

public interface ManageQuotaUseCase {

    WorkspaceQuota setQuota(Long workspaceId, WorkspaceQuota quota);

    WorkspaceQuota getQuota(Long workspaceId);
}
