package com.kubemanager.auth.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.auth.adapter.in.rest.dto.LoginRequest;
import com.kubemanager.auth.adapter.in.rest.dto.LoginResponse;
import com.kubemanager.auth.adapter.in.rest.dto.LogoutRequest;
import com.kubemanager.auth.adapter.in.rest.dto.RefreshTokenRequest;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.LoginUseCase;
import com.kubemanager.auth.application.port.in.LogoutUseCase;
import com.kubemanager.auth.application.port.in.RefreshTokenUseCase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("AuthController MockMvc 테스트")
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private LoginUseCase loginUseCase;

    @Mock
    private LogoutUseCase logoutUseCase;

    @Mock
    private RefreshTokenUseCase refreshTokenUseCase;

    @Mock
    private AuthRestMapper mapper;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    @DisplayName("유효한 자격증명으로 로그인 시 200을 반환해야 한다")
    void should_return200_when_loginWithValidCredentials() throws Exception {
        var request = new LoginRequest("testuser", "password123");
        var loginResult = new LoginUseCase.LoginResult(
                "access-token", "refresh-token",
                new LoginUseCase.UserInfo(1L, "testuser", "test@example.com", "Test User", List.of("PLATFORM_ADMIN"))
        );
        var userInfo = new LoginResponse.UserInfoResponse(1L, "testuser", "test@example.com", "Test User", List.of());
        var loginResponse = new LoginResponse("access-token", "refresh-token", userInfo);

        when(loginUseCase.login(any())).thenReturn(loginResult);
        when(mapper.toLoginResponse(any())).thenReturn(loginResponse);

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"));
    }

    @Test
    @DisplayName("유효한 refresh token으로 갱신 시 200을 반환해야 한다")
    void should_return200_when_refreshWithValidToken() throws Exception {
        var request = new RefreshTokenRequest("valid-refresh-token");
        var result = new RefreshTokenUseCase.RefreshResult("new-access-token", "new-refresh-token");

        when(refreshTokenUseCase.refresh(any())).thenReturn(result);

        mockMvc.perform(post("/api/v1/auth/token/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").value("new-access-token"));
    }

    @Test
    @DisplayName("로그아웃 요청 시 200을 반환해야 한다")
    void should_return200_when_logout() throws Exception {
        doNothing().when(logoutUseCase).logout(any(), any());
        var request = new LogoutRequest("refresh-token");

        mockMvc.perform(post("/api/v1/auth/logout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
