package com.kubemanager.workspace.application.port.in;

import com.kubemanager.workspace.domain.model.WorkspaceMember;

import java.util.List;

public interface ManageMemberUseCase {

    WorkspaceMember addMember(Long workspaceId, Long userId, Long roleId);

    void removeMember(Long workspaceId, Long userId);

    WorkspaceMember changeMemberRole(Long workspaceId, Long userId, Long roleId);

    List<WorkspaceMember> listMembers(Long workspaceId);
}
