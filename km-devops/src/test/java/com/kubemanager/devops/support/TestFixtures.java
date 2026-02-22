package com.kubemanager.devops.support;

import com.kubemanager.devops.domain.model.ArgoCDApplication;
import com.kubemanager.devops.domain.model.CredentialType;
import com.kubemanager.devops.domain.model.GitCredential;
import com.kubemanager.devops.domain.model.GitProvider;
import com.kubemanager.devops.domain.model.GitRepository;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineRun;
import com.kubemanager.devops.domain.model.PipelineSource;
import com.kubemanager.devops.domain.model.PipelineStatus;
import com.kubemanager.devops.domain.model.PipelineType;
import com.kubemanager.devops.domain.model.TriggerType;

import java.time.Instant;
import java.util.Map;

public class TestFixtures {

    public static Pipeline aPipeline() {
        return aPipeline(1L, "test-pipeline");
    }

    public static Pipeline aPipeline(Long id, String name) {
        return new Pipeline(
                id,
                name,
                "Description for " + name,
                1L,
                1L,
                "default",
                PipelineType.TEKTON,
                new PipelineSource(1L, "main", "pipeline.yaml"),
                TriggerType.MANUAL,
                null,
                null,
                true,
                1L,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static Pipeline aDisabledPipeline() {
        return new Pipeline(
                2L,
                "disabled-pipeline",
                "Disabled pipeline",
                1L,
                1L,
                "default",
                PipelineType.TEKTON,
                new PipelineSource(1L, "main", "pipeline.yaml"),
                TriggerType.MANUAL,
                null,
                null,
                false,
                1L,
                Instant.now(),
                Instant.now(),
                null
        );
    }

    public static Pipeline aDeletedPipeline() {
        return new Pipeline(
                3L,
                "deleted-pipeline",
                "Deleted pipeline",
                1L,
                1L,
                "default",
                PipelineType.TEKTON,
                new PipelineSource(1L, "main", "pipeline.yaml"),
                TriggerType.MANUAL,
                null,
                null,
                true,
                1L,
                Instant.now(),
                Instant.now(),
                Instant.now()
        );
    }

    public static PipelineRun aPipelineRun() {
        return aPipelineRun(1L, 1L, "test-pipeline-run-abc12345");
    }

    public static PipelineRun aPipelineRun(Long id, Long pipelineId, String runName) {
        return new PipelineRun(
                id,
                pipelineId,
                runName,
                PipelineStatus.RUNNING,
                TriggerType.MANUAL,
                Map.of(),
                Map.of("env", "dev"),
                Instant.now(),
                null,
                null,
                1L
        );
    }

    public static GitRepository aGitRepository() {
        return aGitRepository(1L, "test-repo");
    }

    public static GitRepository aGitRepository(Long id, String name) {
        return new GitRepository(
                id,
                name,
                "https://github.com/test/" + name + ".git",
                GitProvider.GITHUB,
                "main",
                1L,
                1L,
                null,
                null,
                Instant.now(),
                Instant.now()
        );
    }

    public static GitCredential aCredential() {
        return aCredential(1L, "test-credential");
    }

    public static GitCredential aCredential(Long id, String name) {
        return new GitCredential(
                id,
                name,
                1L,
                CredentialType.TOKEN,
                "encrypted-token-data",
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static ArgoCDApplication anArgoCDApplication() {
        return anArgoCDApplication(1L, "test-app");
    }

    public static ArgoCDApplication anArgoCDApplication(Long id, String name) {
        return new ArgoCDApplication(
                id,
                name,
                1L,
                1L,
                "default",
                name + "-argocd",
                "https://github.com/test/repo.git",
                "k8s/",
                "Synced",
                "Healthy",
                Instant.now(),
                Instant.now(),
                Instant.now()
        );
    }
}
