package com.kubemanager.common.core.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
    String code,
    String message,
    String detail,
    Instant timestamp,
    String traceId,
    String path,
    List<ValidationError> validationErrors
) {
    public record ValidationError(
        String field,
        String message,
        Object rejectedValue
    ) {}
}
