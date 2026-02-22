package com.kubemanager.resource.config;

import com.kubemanager.common.core.constant.Headers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ClusterServiceClientConfig {

    @Value("${km.services.cluster.url:http://localhost:8082}")
    private String clusterServiceUrl;

    @Bean
    public RestClient clusterRestClient() {
        return RestClient.builder()
                .baseUrl(clusterServiceUrl)
                .defaultHeader(Headers.X_USER_ID, "0")
                .defaultHeader(Headers.X_USER_NAME, "km-resource-system")
                .defaultHeader(Headers.X_USER_ROLES, "PLATFORM_ADMIN")
                .build();
    }
}
