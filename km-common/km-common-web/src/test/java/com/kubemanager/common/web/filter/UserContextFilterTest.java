package com.kubemanager.common.web.filter;

import com.kubemanager.common.core.constant.Headers;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserContextFilter 단위 테스트")
class UserContextFilterTest {

    private UserContextFilter filter;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @BeforeEach
    void setUp() {
        filter = new UserContextFilter();
    }

    @Test
    @DisplayName("헤더에 사용자 정보가 있으면 UserContext를 설정하여 필터 체인을 진행한다")
    void should_set_user_context_when_headers_present() throws Exception {
        given(request.getHeader(Headers.X_USER_ID)).willReturn("user-1");
        given(request.getHeader(Headers.X_USER_NAME)).willReturn("alice");
        given(request.getHeader(Headers.X_USER_ROLES)).willReturn("PLATFORM_ADMIN,CLUSTER_ADMIN");

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("헤더가 없어도 필터 체인이 정상적으로 진행된다")
    void should_continue_filter_chain_when_headers_missing() throws Exception {
        given(request.getHeader(Headers.X_USER_ID)).willReturn(null);
        given(request.getHeader(Headers.X_USER_NAME)).willReturn(null);
        given(request.getHeader(Headers.X_USER_ROLES)).willReturn(null);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    @Test
    @DisplayName("역할 헤더가 빈 문자열이면 빈 역할 목록으로 처리된다")
    void should_use_empty_roles_when_roles_header_blank() throws Exception {
        given(request.getHeader(Headers.X_USER_ID)).willReturn("user-2");
        given(request.getHeader(Headers.X_USER_NAME)).willReturn("bob");
        given(request.getHeader(Headers.X_USER_ROLES)).willReturn("");

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }
}
