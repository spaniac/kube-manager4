package com.kubemanager.auth.adapter.in.rest.dto;

import java.util.List;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        UserInfoResponse user
) {
    public record UserInfoResponse(
            Long id,
            String username,
            String email,
            String displayName,
            List<String> roles
    ) {}
}
