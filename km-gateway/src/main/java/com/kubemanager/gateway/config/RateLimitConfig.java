package com.kubemanager.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.kubemanager.common.core.constant.Headers;

import reactor.core.publisher.Mono;

/**
 * Rate limiting configuration using Redis-based RequestRateLimiter.
 * Provides key resolvers for identifying rate-limit buckets.
 */
@Configuration
public class RateLimitConfig {

    /**
     * Resolves rate limit key by client IP address.
     * Used for unauthenticated endpoints (e.g., login).
     */
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> {
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }

    /**
     * Resolves rate limit key by authenticated user ID.
     * Falls back to IP address if user is not authenticated.
     */
    @Bean
    @Primary
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String userId = exchange.getRequest().getHeaders().getFirst(Headers.X_USER_ID);
            if (userId != null && !userId.isBlank()) {
                return Mono.just(userId);
            }
            String ip = exchange.getRequest().getRemoteAddress() != null
                    ? exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }
}
