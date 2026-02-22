package com.kubemanager.appstore.adapter.in.rest.dto;

import java.time.Instant;
import java.util.List;

public record AppTemplateResponse(
        Long id,
        Long chartRepoId,
        String chartName,
        String displayName,
        String description,
        String iconUrl,
        String category,
        String homeUrl,
        List<String> sourceUrls,
        List<String> keywords,
        boolean isFeatured,
        Instant createdAt,
        Instant updatedAt
) {}
