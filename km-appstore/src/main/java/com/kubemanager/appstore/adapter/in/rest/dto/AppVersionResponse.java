package com.kubemanager.appstore.adapter.in.rest.dto;

import java.time.Instant;

public record AppVersionResponse(
        Long id,
        Long templateId,
        String chartVersion,
        String appVersion,
        String readme,
        String valuesYaml,
        String valuesSchema,
        String chartUrl,
        String digest,
        boolean isLatest,
        Instant createdAt
) {}
