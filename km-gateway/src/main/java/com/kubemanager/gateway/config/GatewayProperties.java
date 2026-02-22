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
            String resource,
            String workspace,
            String monitor,
            String logging,
            String notification,
            String devops,
            String appstore,
            String edge
    ) {
        public ServiceUrls {
            if (auth == null) auth = "http://localhost:8081";
            if (cluster == null) cluster = "http://localhost:8082";
            if (resource == null) resource = "http://localhost:8083";
            if (workspace == null) workspace = "http://localhost:8084";
            if (monitor == null) monitor = "http://localhost:8085";
            if (logging == null) logging = "http://localhost:8086";
            if (notification == null) notification = "http://localhost:8090";
            if (devops == null) devops = "http://localhost:8087";
            if (appstore == null) appstore = "http://localhost:8088";
            if (edge == null) edge = "http://localhost:8089";
        }
    }

    public GatewayProperties {
        if (corsAllowedOrigins == null) corsAllowedOrigins = List.of("http://localhost:3000");
        if (services == null) services = new ServiceUrls(null, null, null, null, null, null, null, null, null, null);
    }
}
