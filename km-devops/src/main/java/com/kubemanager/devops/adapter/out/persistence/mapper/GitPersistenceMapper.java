package com.kubemanager.devops.adapter.out.persistence.mapper;

import com.kubemanager.devops.adapter.out.persistence.entity.ArgoCDApplicationEntity;
import com.kubemanager.devops.adapter.out.persistence.entity.GitCredentialEntity;
import com.kubemanager.devops.adapter.out.persistence.entity.GitRepositoryEntity;
import com.kubemanager.devops.domain.model.ArgoCDApplication;
import com.kubemanager.devops.domain.model.CredentialType;
import com.kubemanager.devops.domain.model.GitCredential;
import com.kubemanager.devops.domain.model.GitProvider;
import com.kubemanager.devops.domain.model.GitRepository;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface GitPersistenceMapper {

    default GitRepository toDomain(GitRepositoryEntity entity) {
        if (entity == null) return null;
        return new GitRepository(
                entity.getId(),
                entity.getName(),
                entity.getUrl(),
                entity.getProvider() != null ? GitProvider.valueOf(entity.getProvider()) : null,
                entity.getDefaultBranch(),
                entity.getCredentialId(),
                entity.getWorkspaceId(),
                entity.getWebhookSecretEncrypted(),
                entity.getLastSyncedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default GitRepositoryEntity toEntity(GitRepository domain) {
        if (domain == null) return null;
        return GitRepositoryEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .url(domain.url())
                .provider(domain.provider() != null ? domain.provider().name() : null)
                .defaultBranch(domain.defaultBranch())
                .credentialId(domain.credentialId())
                .workspaceId(domain.workspaceId())
                .webhookSecretEncrypted(domain.webhookSecretEncrypted())
                .lastSyncedAt(domain.lastSyncedAt())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default GitCredential toDomain(GitCredentialEntity entity) {
        if (entity == null) return null;
        return new GitCredential(
                entity.getId(),
                entity.getName(),
                entity.getWorkspaceId(),
                entity.getCredentialType() != null ? CredentialType.valueOf(entity.getCredentialType()) : null,
                entity.getDataEncrypted(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default GitCredentialEntity toEntity(GitCredential domain) {
        if (domain == null) return null;
        return GitCredentialEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .workspaceId(domain.workspaceId())
                .credentialType(domain.credentialType() != null ? domain.credentialType().name() : null)
                .dataEncrypted(domain.dataEncrypted())
                .createdBy(domain.createdBy())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }

    default ArgoCDApplication toDomain(ArgoCDApplicationEntity entity) {
        if (entity == null) return null;
        return new ArgoCDApplication(
                entity.getId(),
                entity.getName(),
                entity.getWorkspaceId(),
                entity.getClusterId(),
                entity.getNamespace(),
                entity.getArgocdName(),
                entity.getGitRepoUrl(),
                entity.getGitPath(),
                entity.getSyncStatus(),
                entity.getHealthStatus(),
                entity.getLastSyncedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    default ArgoCDApplicationEntity toEntity(ArgoCDApplication domain) {
        if (domain == null) return null;
        return ArgoCDApplicationEntity.builder()
                .id(domain.id())
                .name(domain.name())
                .workspaceId(domain.workspaceId())
                .clusterId(domain.clusterId())
                .namespace(domain.namespace())
                .argocdName(domain.argocdName())
                .gitRepoUrl(domain.gitRepoUrl())
                .gitPath(domain.gitPath())
                .syncStatus(domain.syncStatus())
                .healthStatus(domain.healthStatus())
                .lastSyncedAt(domain.lastSyncedAt())
                .createdAt(domain.createdAt())
                .updatedAt(domain.updatedAt())
                .build();
    }
}
