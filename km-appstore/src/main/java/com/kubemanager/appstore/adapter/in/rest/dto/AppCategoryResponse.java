package com.kubemanager.appstore.adapter.in.rest.dto;

public record AppCategoryResponse(
        Long id,
        String name,
        String displayName,
        String icon,
        String description,
        int sortOrder
) {}
