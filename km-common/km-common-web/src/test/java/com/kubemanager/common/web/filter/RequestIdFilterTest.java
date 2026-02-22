package com.kubemanager.common.web.filter;

import com.kubemanager.common.core.constant.Headers;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("RequestIdFilter 단위 테스트")
class RequestIdFilterTest {

    private RequestIdFilter filter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new RequestIdFilter();
    }

    @Test
    @DisplayName("요청에 X-Request-Id 헤더가 있으면 해당 값을 응답에 설정한다")
    void should_use_existing_request_id_when_header_present() throws Exception {
        given(request.getHeader(Headers.X_REQUEST_ID)).willReturn("existing-request-id");

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq(Headers.X_REQUEST_ID), eq("existing-request-id"));
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("요청에 X-Request-Id 헤더가 없으면 새 UUID를 생성하여 설정한다")
    void should_generate_new_uuid_when_no_request_id_header() throws Exception {
        given(request.getHeader(Headers.X_REQUEST_ID)).willReturn(null);

        ArgumentCaptor<String> idCaptor = ArgumentCaptor.forClass(String.class);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq(Headers.X_REQUEST_ID), idCaptor.capture());
        String generatedId = idCaptor.getValue();
        assertThat(generatedId).isNotBlank();
        assertThat(generatedId).hasSize(36); // UUID format
        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("X-Request-Id 헤더가 빈 문자열이면 새 UUID를 생성한다")
    void should_generate_new_uuid_when_blank_request_id_header() throws Exception {
        given(request.getHeader(Headers.X_REQUEST_ID)).willReturn("   ");

        ArgumentCaptor<String> idCaptor = ArgumentCaptor.forClass(String.class);

        filter.doFilterInternal(request, response, filterChain);

        verify(response).setHeader(eq(Headers.X_REQUEST_ID), idCaptor.capture());
        assertThat(idCaptor.getValue()).hasSize(36);
    }
}
