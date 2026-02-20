package com.kubemanager.gateway.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "km.gateway")
public record GatewayProperties(
        List<String> corsAllowedOrigins,
        ServiceUrls services
) {
    public record ServiceUrls(
            String auth,
            String cluster,
            String resource
    ) {
        public ServiceUrls {
            if (auth == null) auth = "http://localhost:8081";
            if (cluster == null) cluster = "http://localhost:8082";
            if (resource == null) resource = "http://localhost:8083";
        }
    }

    public GatewayProperties {
        if (corsAllowedOrigins == null) corsAllowedOrigins = List.of("http://localhost:3000");
        if (services == null) services = new ServiceUrls(null, null, null);
    }
}
