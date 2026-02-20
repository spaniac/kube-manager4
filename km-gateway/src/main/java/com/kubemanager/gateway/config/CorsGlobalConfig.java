package com.kubemanager.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.kubemanager.common.core.constant.Headers;

import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Global CORS configuration for the reactive gateway.
 * Uses the reactive CorsWebFilter (not servlet-based).
 */
@Configuration
@RequiredArgsConstructor
public class CorsGlobalConfig {

    private final GatewayProperties gatewayProperties;

    @Bean
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(gatewayProperties.corsAllowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type",
                Headers.X_REQUEST_ID
        ));
        config.setExposedHeaders(List.of(Headers.X_REQUEST_ID));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsWebFilter(source);
    }
}
