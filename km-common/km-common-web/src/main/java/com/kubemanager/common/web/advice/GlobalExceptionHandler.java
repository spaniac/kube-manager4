package com.kubemanager.common.web.advice;

import java.time.Instant;
import java.util.List;

import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.ErrorResponse;
import com.kubemanager.common.core.dto.ErrorResponse.ValidationError;
import com.kubemanager.common.core.exception.KmException;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(KmException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleKmException(
            KmException ex, HttpServletRequest request) {
        log.warn("Business exception: {} - {}", ex.getCode(), ex.getMessage());
        return buildErrorResponse(ex.getHttpStatus(), ex.getCode(),
                ex.getMessage(), null, request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        var errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new ValidationError(e.getField(), e.getDefaultMessage(),
                        e.getRejectedValue()))
                .toList();
        return buildErrorResponse(400, "KM-CMN-V001",
                "요청 데이터 검증에 실패했습니다.", errors, request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<ErrorResponse>> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error", ex);
        return buildErrorResponse(500, "KM-CMN-S001",
                "내부 서버 오류가 발생했습니다.", null, request);
    }

    private ResponseEntity<ApiResponse<ErrorResponse>> buildErrorResponse(
            int status, String code, String message,
            List<ValidationError> validationErrors, HttpServletRequest request) {
        var error = new ErrorResponse(code, message, null,
                Instant.now(), MDC.get("traceId"), request.getRequestURI(),
                validationErrors);
        return ResponseEntity.status(status).body(ApiResponse.of(error));
    }
}
