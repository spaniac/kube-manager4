package com.kubemanager.monitor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${km.services.cluster-url:http://localhost:8082}")
    private String clusterServiceUrl;

    @Value("${km.monitor.prometheus-url:http://localhost:9090}")
    private String prometheusUrl;

    @Bean
    public RestClient clusterRestClient() {
        return RestClient.builder()
                .baseUrl(clusterServiceUrl)
                .build();
    }

    @Bean
    public WebClient prometheusWebClient() {
        return WebClient.builder()
                .baseUrl(prometheusUrl)
                .build();
    }
}
