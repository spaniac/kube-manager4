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
        String workspaceUri = props.services().workspace();
        String monitorUri = props.services().monitor();
        String loggingUri = props.services().logging();
        String notificationUri = props.services().notification();
        String devopsUri = props.services().devops();
        String appstoreUri = props.services().appstore();
        String edgeUri = props.services().edge();

        return builder.routes()

                // DevOps service routes
                .route("devops-service", r -> r
                        .path("/api/v1/devops/**")
                        .uri(devopsUri))

                // AppStore service routes
                .route("appstore-service", r -> r
                        .path("/api/v1/appstore/**")
                        .uri(appstoreUri))

                // Edge service routes
                .route("edge-service", r -> r
                        .path("/api/v1/edge/**")
                        .uri(edgeUri))

                // Auth service routes
                .route("auth-service", r -> r
                        .path("/api/v1/auth/**", "/api/v1/users/**",
                                "/api/v1/roles/**", "/api/v1/role-bindings/**")
                        .uri(authUri))

                // Workspace service routes (add BEFORE cluster routes)
                .route("workspace-service", r -> r
                        .path("/api/v1/workspaces/**")
                        .uri(workspaceUri))

                // Monitor service routes
                .route("monitor-service", r -> r
                        .path("/api/v1/monitoring/**")
                        .uri(monitorUri))

                // Logging service routes
                .route("logging-service", r -> r
                        .path("/api/v1/audit-logs/**", "/api/v1/logging/**")
                        .uri(loggingUri))

                // Notification service routes (SSE needs specific route)
                .route("notification-sse-service", r -> r
                        .path("/api/v1/notifications/me/stream")
                        .uri(notificationUri))

                .route("notification-service", r -> r
                        .path("/api/v1/notifications/**")
                        .uri(notificationUri))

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
