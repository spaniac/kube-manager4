package com.kubemanager.edge.config;

import com.kubemanager.common.core.constant.Headers;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class EdgeConfig {

    @Bean
    public RestClient clusterRestClient(
            @Value("${km.services.cluster-url:http://localhost:8082}") String clusterUrl) {
        return RestClient.builder()
                .baseUrl(clusterUrl)
                .defaultHeader(Headers.X_USER_ID, "0")
                .defaultHeader(Headers.X_USER_NAME, "km-edge-system")
                .defaultHeader(Headers.X_USER_ROLES, "PLATFORM_ADMIN")
                .build();
    }
}
