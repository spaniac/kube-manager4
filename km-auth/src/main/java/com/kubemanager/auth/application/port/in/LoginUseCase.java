package com.kubemanager.auth.application.port.in;

public interface LoginUseCase {

    record LoginCommand(String username, String password, String ipAddress, String userAgent) {}

    record LoginResult(String accessToken, String refreshToken, UserInfo user) {}

    record UserInfo(Long id, String username, String email, String displayName, java.util.List<String> roles) {}

    LoginResult login(LoginCommand command);
}
