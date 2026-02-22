package com.kubemanager.appstore.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppstoreConfig {

    @Bean
    public RestClient clusterRestClient(
            @Value("${km.services.cluster-url:http://localhost:8082}") String clusterUrl) {
        return RestClient.builder()
                .baseUrl(clusterUrl)
                .build();
    }
}
