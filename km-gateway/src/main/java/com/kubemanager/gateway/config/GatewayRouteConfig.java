package com.kubemanager.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Java-based route configuration for Spring Cloud Gateway.
 * Ordering matters: more specific routes must be defined before generic ones.
 */
@Configuration
public class GatewayRouteConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder, GatewayProperties props) {
        String authUri = props.services().auth();
        String clusterUri = props.services().cluster();
        String resourceUri = props.services().resource();

        return builder.routes()

                // Auth service routes
                .route("auth-service", r -> r
                        .path("/api/v1/auth/**", "/api/v1/users/**",
                                "/api/v1/roles/**", "/api/v1/role-bindings/**")
                        .uri(authUri))

                // Resource service: k8s proxy (MUST be before cluster route)
                .route("resource-k8s-service", r -> r
                        .path("/api/v1/clusters/*/k8s/**")
                        .uri(resourceUri))

                // Resource service: SSE watch (MUST be before cluster route)
                .route("resource-watch-service", r -> r
                        .path("/api/v1/clusters/*/watch/**")
                        .uri(resourceUri))

                // Cluster service (generic cluster routes)
                .route("cluster-service", r -> r
                        .path("/api/v1/clusters/**")
                        .uri(clusterUri))

                .build();
    }
}
