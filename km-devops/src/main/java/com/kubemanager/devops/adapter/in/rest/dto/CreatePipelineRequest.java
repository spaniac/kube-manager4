package com.kubemanager.devops.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePipelineRequest(
        @NotBlank @Size(max = 100) String name,
        String description,
        @NotNull Long workspaceId,
        @NotNull Long clusterId,
        @NotBlank String namespace,
        String pipelineType,
        Long gitRepoId,
        String gitBranch,
        String pipelineFilePath,
        String triggerType,
        Long createdBy
) {}
