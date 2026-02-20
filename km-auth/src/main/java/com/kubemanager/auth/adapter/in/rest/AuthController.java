package com.kubemanager.auth.adapter.in.rest;

import com.kubemanager.auth.adapter.in.rest.dto.LoginRequest;
import com.kubemanager.auth.adapter.in.rest.dto.LoginResponse;
import com.kubemanager.auth.adapter.in.rest.dto.LogoutRequest;
import com.kubemanager.auth.adapter.in.rest.dto.RefreshTokenRequest;
import com.kubemanager.auth.adapter.in.rest.dto.TokenResponse;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.LoginUseCase;
import com.kubemanager.auth.application.port.in.LogoutUseCase;
import com.kubemanager.auth.application.port.in.RefreshTokenUseCase;
import com.kubemanager.common.core.dto.ApiResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final AuthRestMapper mapper;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        var command = new LoginUseCase.LoginCommand(
                request.username(),
                request.password(),
                httpRequest.getRemoteAddr(),
                httpRequest.getHeader(HttpHeaders.USER_AGENT)
        );
        var result = loginUseCase.login(command);
        return ApiResponse.of(mapper.toLoginResponse(result));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @RequestBody(required = false) LogoutRequest request,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {
        String accessToken = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            accessToken = authHeader.substring(7);
        }
        String refreshToken = request != null ? request.refreshToken() : null;
        logoutUseCase.logout(accessToken, refreshToken);
        return ApiResponse.of(null);
    }

    @PostMapping("/token/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        var command = new RefreshTokenUseCase.RefreshCommand(request.refreshToken());
        var result = refreshTokenUseCase.refresh(command);
        return ApiResponse.of(new TokenResponse(result.accessToken(), result.refreshToken()));
    }
}
