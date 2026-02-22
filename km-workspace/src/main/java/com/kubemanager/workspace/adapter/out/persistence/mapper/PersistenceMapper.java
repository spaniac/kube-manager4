package com.kubemanager.workspace.adapter.out.persistence.mapper;

import com.kubemanager.workspace.adapter.out.persistence.entity.NamespaceBindingEntity;
import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceEntity;
import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceMemberEntity;
import com.kubemanager.workspace.adapter.out.persistence.entity.WorkspaceQuotaEntity;
import com.kubemanager.workspace.domain.model.NamespaceBinding;
import com.kubemanager.workspace.domain.model.Workspace;
import com.kubemanager.workspace.domain.model.WorkspaceMember;
import com.kubemanager.workspace.domain.model.WorkspaceQuota;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersistenceMapper {

    default Workspace toDomain(WorkspaceEntity entity) {
        if (entity == null) return null;
        return new Workspace(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getOwnerId(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt()
        );
    }

    default WorkspaceEntity toEntity(Workspace domain) {
        if (domain == null) return null;
        return WorkspaceEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .displayName(domain.displayName())
                .description(domain.description())
                .ownerId(domain.ownerId())
                .status(domain.status())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .deletedAt(domain.deletedAt())
                .build();
    }

    default WorkspaceMember toDomain(WorkspaceMemberEntity entity) {
        if (entity == null) return null;
        return new WorkspaceMember(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getUserId(),
                entity.getRoleId(),
                entity.getJoinedAt()
        );
    }

    default WorkspaceMemberEntity toEntity(WorkspaceMember domain) {
        if (domain == null) return null;
        return WorkspaceMemberEntity.builder()
                .id(domain.id())
                .workspaceId(domain.workspaceId())
                .userId(domain.userId())
                .roleId(domain.roleId())
                .joinedAt(domain.joinedAt())
                .build();
    }

    default NamespaceBinding toDomain(NamespaceBindingEntity entity) {
        if (entity == null) return null;
        return new NamespaceBinding(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.isManaged(),
                entity.getCreatedAt()
        );
    }

    default NamespaceBindingEntity toEntity(NamespaceBinding domain) {
        if (domain == null) return null;
        return NamespaceBindingEntity.builder()
                .id(domain.id())
                .workspaceId(domain.workspaceId())
                .clusterId(domain.clusterId())
                .namespace(domain.namespace())
                .isManaged(domain.isManaged())
                .createdAt(domain.createdAt())
                .build();
    }

    default WorkspaceQuota toDomain(WorkspaceQuotaEntity entity) {
        if (entity == null) return null;
        return new WorkspaceQuota(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getCpuLimit(),
                entity.getMemoryLimit(),
                entity.getPodLimit(),
                entity.getNamespaceLimit(),
                entity.getStorageLimit(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default WorkspaceQuotaEntity toEntity(WorkspaceQuota domain) {
        if (domain == null) return null;
        return WorkspaceQuotaEntity.builder()
                .id(domain.id())
                .workspaceId(domain.workspaceId())
                .cpuLimit(domain.cpuLimit())
                .memoryLimit(domain.memoryLimit())
                .podLimit(domain.podLimit())
                .namespaceLimit(domain.namespaceLimit())
                .storageLimit(domain.storageLimit())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }
}
