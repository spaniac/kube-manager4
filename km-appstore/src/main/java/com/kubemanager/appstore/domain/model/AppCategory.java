package com.kubemanager.appstore.domain.model;

public record AppCategory(
        Long id,
        String name,
        String displayName,
        String icon,
        String description,
        int sortOrder
) {}
