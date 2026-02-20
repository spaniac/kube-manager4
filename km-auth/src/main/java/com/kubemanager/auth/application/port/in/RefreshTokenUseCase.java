package com.kubemanager.auth.application.port.in;

public interface RefreshTokenUseCase {

    record RefreshCommand(String refreshToken) {}

    record RefreshResult(String accessToken, String refreshToken) {}

    RefreshResult refresh(RefreshCommand command);
}
