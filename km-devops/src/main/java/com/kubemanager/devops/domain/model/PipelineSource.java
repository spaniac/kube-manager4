package com.kubemanager.devops.domain.model;

public record PipelineSource(
        Long gitRepoId,
        String gitBranch,
        String pipelineFilePath
) {}
