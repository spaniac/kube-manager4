package com.kubemanager.workspace.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class WebClientConfig {

    @Value("${km.services.cluster-url:http://localhost:8082}")
    private String clusterServiceUrl;

    @Bean
    public RestClient clusterRestClient() {
        return RestClient.builder()
                .baseUrl(clusterServiceUrl)
                .build();
    }
}
