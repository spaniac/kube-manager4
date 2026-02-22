package com.kubemanager.common.core.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PageRequest(
    @Min(1) Integer page,
    @Min(1) @Max(100) Integer size,
    String sort,
    String search
) {
    public PageRequest {
        if (page == null || page <= 0) page = 1;
        if (size == null || size <= 0) size = 20;
    }

    public PageRequest() {
        this(1, 20, null, null);
    }

    public org.springframework.data.domain.PageRequest toSpringPageable() {
        var springSort = org.springframework.data.domain.Sort.unsorted();
        if (sort != null && !sort.isBlank()) {
            var parts = sort.split(",");
            var direction = parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim())
                ? org.springframework.data.domain.Sort.Direction.DESC
                : org.springframework.data.domain.Sort.Direction.ASC;
            springSort = org.springframework.data.domain.Sort.by(direction, parts[0].trim());
        }
        return org.springframework.data.domain.PageRequest.of(page - 1, size, springSort);
    }
}
