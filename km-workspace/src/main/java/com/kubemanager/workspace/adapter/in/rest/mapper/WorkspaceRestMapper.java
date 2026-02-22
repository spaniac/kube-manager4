package com.kubemanager.workspace.adapter.in.rest.mapper;

import com.kubemanager.workspace.adapter.in.rest.dto.NamespaceBindingResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceMemberResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceQuotaResponse;
import com.kubemanager.workspace.adapter.in.rest.dto.WorkspaceResponse;
import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface WorkspaceRestMapper {

    default WorkspaceResponse toResponse(Workspace workspace) {
        if (workspace == null) return null;
        return new WorkspaceResponse(
                workspace.id(),
                workspace.name(),
                workspace.displayName(),
                workspace.description(),
                workspace.ownerId(),
                workspace.status(),
                workspace.createdAt(),
                workspace.updatedAt()
        );
    }

    default WorkspaceMemberResponse toResponse(WorkspaceMember member) {
        if (member == null) return null;
        return new WorkspaceMemberResponse(
                member.id(),
                member.workspaceId(),
                member.userId(),
                member.roleId(),
                member.joinedAt()
        );
    }

    default NamespaceBindingResponse toResponse(NamespaceBinding binding) {
        if (binding == null) return null;
        return new NamespaceBindingResponse(
                binding.id(),
                binding.workspaceId(),
                binding.clusterId(),
                binding.namespace(),
                binding.isManaged(),
                binding.createdAt()
        );
    }

    default WorkspaceQuotaResponse toResponse(WorkspaceQuota quota) {
        if (quota == null) return null;
        return new WorkspaceQuotaResponse(
                quota.id(),
                quota.workspaceId(),
                quota.cpuLimit(),
                quota.memoryLimit(),
                quota.podLimit(),
                quota.namespaceLimit(),
                quota.storageLimit(),
                quota.createdAt(),
                quota.updatedAt()
        );
    }
}
