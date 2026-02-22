package com.kubemanager.common.core.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KmException 단위 테스트")
class KmExceptionTest {

    @Test
    @DisplayName("에러 코드로 KmException을 생성할 수 있다")
    void should_create_exception_when_error_code_provided() {
        KmException exception = new KmException(CommonErrorCode.NOT_FOUND);

        assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.NOT_FOUND);
        assertThat(exception.getMessage()).isEqualTo(CommonErrorCode.NOT_FOUND.getMessage());
        assertThat(exception.getHttpStatus()).isEqualTo(404);
        assertThat(exception.getCode()).isEqualTo("KM-CMN-N001");
    }

    @Test
    @DisplayName("에러 코드와 원인으로 KmException을 생성할 수 있다")
    void should_create_exception_with_cause_when_provided() {
        RuntimeException cause = new RuntimeException("original error");

        KmException exception = new KmException(CommonErrorCode.INTERNAL_ERROR, cause);

        assertThat(exception.getCause()).isEqualTo(cause);
        assertThat(exception.getErrorCode()).isEqualTo(CommonErrorCode.INTERNAL_ERROR);
        assertThat(exception.getHttpStatus()).isEqualTo(500);
    }

    @Test
    @DisplayName("에러 코드의 HTTP 상태코드를 반환한다")
    void should_return_http_status_from_error_code() {
        KmException unauthorizedException = new KmException(CommonErrorCode.UNAUTHORIZED);
        KmException forbiddenException = new KmException(CommonErrorCode.FORBIDDEN);
        KmException conflictException = new KmException(CommonErrorCode.CONFLICT);

        assertThat(unauthorizedException.getHttpStatus()).isEqualTo(401);
        assertThat(forbiddenException.getHttpStatus()).isEqualTo(403);
        assertThat(conflictException.getHttpStatus()).isEqualTo(409);
    }

    @Test
    @DisplayName("에러 코드 형식이 KM- 접두어로 시작한다")
    void should_start_with_km_prefix_in_code() {
        KmException exception = new KmException(CommonErrorCode.VALIDATION_FAILED);

        assertThat(exception.getCode()).startsWith("KM-");
    }

    @Test
    @DisplayName("추가 인자와 함께 KmException을 생성할 수 있다")
    void should_create_exception_with_args_when_provided() {
        KmException exception = new KmException(CommonErrorCode.NOT_FOUND, "userId", 42L);

        assertThat(exception.getArgs()).contains("userId", 42L);
    }
}
