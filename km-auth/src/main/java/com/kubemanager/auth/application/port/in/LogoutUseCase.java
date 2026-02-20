package com.kubemanager.auth.application.port.in;

public interface LogoutUseCase {

    void logout(String accessToken, String refreshToken);
}
