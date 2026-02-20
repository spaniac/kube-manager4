package com.kubemanager.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import com.kubemanager.gateway.config.GatewayProperties;

@SpringBootApplication
@EnableConfigurationProperties(GatewayProperties.class)
public class KmGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmGatewayApplication.class, args);
    }
}
