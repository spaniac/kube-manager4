package com.kubemanager.devops.adapter.in.rest.dto;

public record UpdatePipelineRequest(
        String name,
        String description,
        Long gitRepoId,
        String gitBranch,
        String pipelineFilePath,
        String triggerType,
        boolean isEnabled
) {}
