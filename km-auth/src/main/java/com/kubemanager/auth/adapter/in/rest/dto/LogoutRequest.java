package com.kubemanager.auth.adapter.in.rest.dto;

public record LogoutRequest(
        String refreshToken
) {}
