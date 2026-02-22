package com.kubemanager.devops.adapter.in.rest.mapper;

import com.kubemanager.devops.adapter.in.rest.dto.ArgoCDApplicationResponse;
import com.kubemanager.devops.adapter.in.rest.dto.CredentialResponse;
import com.kubemanager.devops.adapter.in.rest.dto.GitRepositoryResponse;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineResponse;
import com.kubemanager.devops.adapter.in.rest.dto.PipelineRunResponse;
import com.kubemanager.devops.domain.model.ArgoCDApplication;
import com.kubemanager.devops.domain.model.GitCredential;
import com.kubemanager.devops.domain.model.GitRepository;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineRun;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DevopsRestMapper {

    default PipelineResponse toResponse(Pipeline pipeline) {
        if (pipeline == null) return null;
        return new PipelineResponse(
                pipeline.id(),
                pipeline.name(),
                pipeline.description(),
                pipeline.workspaceId(),
                pipeline.clusterId(),
                pipeline.namespace(),
                pipeline.pipelineType() != null ? pipeline.pipelineType().name() : null,
                pipeline.source() != null ? pipeline.source().gitRepoId() : null,
                pipeline.source() != null ? pipeline.source().gitBranch() : null,
                pipeline.source() != null ? pipeline.source().pipelineFilePath() : null,
                pipeline.triggerType() != null ? pipeline.triggerType().name() : null,
                pipeline.lastRunStatus() != null ? pipeline.lastRunStatus().name() : null,
                pipeline.lastRunAt(),
                pipeline.isEnabled(),
                pipeline.createdBy(),
                pipeline.createdAt(),
                pipeline.updatedAt()
        );
    }

    default PipelineRunResponse toResponse(PipelineRun run) {
        if (run == null) return null;
        return new PipelineRunResponse(
                run.id(),
                run.pipelineId(),
                run.runName(),
                run.status() != null ? run.status().name() : null,
                run.triggerType() != null ? run.triggerType().name() : null,
                run.params(),
                run.startedAt(),
                run.completedAt(),
                run.durationSeconds(),
                run.createdBy()
        );
    }

    default GitRepositoryResponse toResponse(GitRepository repo) {
        if (repo == null) return null;
        return new GitRepositoryResponse(
                repo.id(),
                repo.name(),
                repo.url(),
                repo.provider() != null ? repo.provider().name() : null,
                repo.defaultBranch(),
                repo.credentialId(),
                repo.workspaceId(),
                repo.lastSyncedAt(),
                repo.createdAt(),
                repo.updatedAt()
        );
    }

    default CredentialResponse toResponse(GitCredential credential) {
        if (credential == null) return null;
        return new CredentialResponse(
                credential.id(),
                credential.name(),
                credential.workspaceId(),
                credential.credentialType() != null ? credential.credentialType().name() : null,
                credential.createdBy(),
                credential.createdAt(),
                credential.updatedAt()
        );
    }

    default ArgoCDApplicationResponse toResponse(ArgoCDApplication app) {
        if (app == null) return null;
        return new ArgoCDApplicationResponse(
                app.id(),
                app.name(),
                app.workspaceId(),
                app.clusterId(),
                app.namespace(),
                app.argocdName(),
                app.gitRepoUrl(),
                app.gitPath(),
                app.syncStatus(),
                app.healthStatus(),
                app.lastSyncedAt(),
                app.createdAt(),
                app.updatedAt()
        );
    }
}
