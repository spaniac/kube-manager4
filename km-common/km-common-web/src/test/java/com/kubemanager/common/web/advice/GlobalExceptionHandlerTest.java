package com.kubemanager.common.web.advice;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.ErrorResponse;
import com.kubemanager.common.core.exception.CommonErrorCode;
import com.kubemanager.common.core.exception.KmException;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler 단위 테스트")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @Mock
    private HttpServletRequest request;

    @Mock
    private MethodArgumentNotValidException validationException;

    @Mock
    private BindingResult bindingResult;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
        given(request.getRequestURI()).willReturn("/api/test");
    }

    @Test
    @DisplayName("KmException 처리 시 적절한 에러 응답을 반환한다")
    void should_return_error_response_when_km_exception() {
        KmException ex = new KmException(CommonErrorCode.NOT_FOUND);

        ResponseEntity<ApiResponse<ErrorResponse>> response = handler.handleKmException(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().data()).isNotNull();
        assertThat(response.getBody().data().code()).isEqualTo("KM-CMN-N001");
    }

    @Test
    @DisplayName("MethodArgumentNotValidException 처리 시 400 응답을 반환한다")
    void should_return_400_when_validation_exception() {
        FieldError fieldError = new FieldError("object", "name", "이름은 필수입니다");
        given(validationException.getBindingResult()).willReturn(bindingResult);
        given(bindingResult.getFieldErrors()).willReturn(List.of(fieldError));

        ResponseEntity<ApiResponse<ErrorResponse>> response =
                handler.handleValidation(validationException, request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().data().code()).isEqualTo("KM-CMN-V001");
        assertThat(response.getBody().data().validationErrors()).hasSize(1);
        assertThat(response.getBody().data().validationErrors().get(0).field()).isEqualTo("name");
    }

    @Test
    @DisplayName("일반 Exception 처리 시 500 응답을 반환한다")
    void should_return_500_when_unexpected_exception() {
        Exception ex = new RuntimeException("unexpected error");

        ResponseEntity<ApiResponse<ErrorResponse>> response = handler.handleUnexpected(ex, request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().data().code()).isEqualTo("KM-CMN-S001");
    }

    @Test
    @DisplayName("에러 응답에 요청 경로가 포함된다")
    void should_include_request_path_in_error_response() {
        KmException ex = new KmException(CommonErrorCode.FORBIDDEN);

        ResponseEntity<ApiResponse<ErrorResponse>> response = handler.handleKmException(ex, request);

        assertThat(response.getBody().data().path()).isEqualTo("/api/test");
    }
}
