package com.kubemanager.auth.adapter.in.rest.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {}
