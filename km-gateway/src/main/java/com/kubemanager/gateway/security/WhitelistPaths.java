package com.kubemanager.gateway.security;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;

/**
 * Paths that skip JWT authentication.
 * Each entry specifies an HTTP method and a path pattern (Ant-style).
 */
public final class WhitelistPaths {

    private WhitelistPaths() {}

    private record WhitelistEntry(HttpMethod method, String pathPrefix) {}

    private static final List<WhitelistEntry> WHITELIST = List.of(
            new WhitelistEntry(HttpMethod.POST, "/api/v1/auth/login"),
            new WhitelistEntry(HttpMethod.POST, "/api/v1/auth/token/refresh"),
            new WhitelistEntry(HttpMethod.GET, "/actuator/health"),
            new WhitelistEntry(HttpMethod.GET, "/actuator/health/liveness"),
            new WhitelistEntry(HttpMethod.GET, "/actuator/health/readiness")
    );

    /**
     * Checks whether the given request matches a whitelisted path and method.
     */
    public static boolean isWhitelisted(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        return WHITELIST.stream()
                .anyMatch(entry -> entry.method().equals(method) && path.equals(entry.pathPrefix()));
    }
}
