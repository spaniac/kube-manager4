package com.kubemanager.gateway.filter;

import java.time.Instant;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.kubemanager.common.core.constant.Headers;
import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.ErrorResponse;
import com.kubemanager.common.core.exception.CommonErrorCode;
import com.kubemanager.common.core.util.JsonUtils;
import com.kubemanager.common.security.jwt.JwtClaims;
import com.kubemanager.common.security.jwt.JwtTokenProvider;
import com.kubemanager.gateway.security.WhitelistPaths;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * JWT authentication filter for the gateway.
 * Validates Bearer tokens and propagates user identity headers to downstream services.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (WhitelistPaths.isWhitelisted(request)) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        String token;
        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            token = authHeader.substring(BEARER_PREFIX.length());
        } else {
            // Fallback to query parameter for WebSocket/SSE (browsers cannot set headers)
            token = request.getQueryParams().getFirst("token");
            if (token == null || token.isBlank()) {
                return writeErrorResponse(exchange, CommonErrorCode.UNAUTHORIZED);
            }
        }

        if (!jwtTokenProvider.validateToken(token)) {
            return writeErrorResponse(exchange, CommonErrorCode.TOKEN_INVALID);
        }

        JwtClaims claims;
        try {
            claims = jwtTokenProvider.parseToken(token);
        } catch (Exception e) {
            log.warn("Failed to parse JWT token: {}", e.getMessage());
            return writeErrorResponse(exchange, CommonErrorCode.TOKEN_INVALID);
        }

        ServerHttpRequest mutatedRequest = request.mutate()
                .header(Headers.X_USER_ID, claims.userId())
                .header(Headers.X_USER_NAME, claims.username())
                .header(Headers.X_USER_ROLES, String.join(",", claims.roles()))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 2;
    }

    private Mono<Void> writeErrorResponse(ServerWebExchange exchange, CommonErrorCode errorCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.valueOf(errorCode.getHttpStatus()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String requestId = exchange.getRequest().getHeaders().getFirst(Headers.X_REQUEST_ID);
        String path = exchange.getRequest().getURI().getPath();

        var errorResponse = new ErrorResponse(
                errorCode.getCode(),
                errorCode.getMessage(),
                null,
                Instant.now(),
                requestId,
                path,
                null
        );
        var apiResponse = new ApiResponse<>(errorResponse,
                new ApiResponse.Meta(requestId, Instant.now()));

        byte[] bytes = JsonUtils.toJson(apiResponse).getBytes();
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
