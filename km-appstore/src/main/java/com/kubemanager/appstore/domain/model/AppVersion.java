package com.kubemanager.appstore.domain.model;

import java.time.Instant;

public record AppVersion(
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
