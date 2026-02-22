package com.kubemanager.appstore.adapter.in.rest.dto;

import java.time.Instant;

public record AppReleaseResponse(
        Long id,
        String releaseName,
        String chartName,
        String chartVersion,
        String appVersion,
        Long clusterId,
        String namespace,
        String status,
        String valuesOverride,
        int revision,
        String notes,
        Long installedBy,
        Instant installedAt,
        Instant updatedAt
) {}
