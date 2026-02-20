package com.kubemanager.common.core.dto;

import java.time.Instant;

import org.slf4j.MDC;

public record ApiResponse<T>(
    T data,
    Meta meta
) {
    public record Meta(
        String requestId,
        Instant timestamp
    ) {}

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, new Meta(
            MDC.get("requestId"),
            Instant.now()
        ));
    }

    public static <T> ApiResponse<PageResponse<T>> ofPage(PageResponse<T> page) {
        return of(page);
    }
}
