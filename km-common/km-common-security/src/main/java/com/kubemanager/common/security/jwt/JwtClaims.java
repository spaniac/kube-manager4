package com.kubemanager.common.security.jwt;

import java.util.List;

public record JwtClaims(
        String userId,
        String username,
        List<String> roles
) {}
