package com.kubemanager.appstore.domain.model;

import java.time.Instant;

public record AppRelease(
        Long id,
        String releaseName,
        Long templateId,
        String chartName,
        String chartVersion,
        String appVersion,
        Long clusterId,
        String namespace,
        Long workspaceId,
        ReleaseStatus status,
        String valuesOverride,
        int revision,
        String notes,
        Long installedBy,
        Instant installedAt,
        Instant updatedAt
) {}
