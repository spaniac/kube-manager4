package com.kubemanager.devops.domain.model;

import java.util.List;

public record TaskRunStatus(
        String name,
        String taskName,
        String status,
        List<StepStatus> steps
) {}
