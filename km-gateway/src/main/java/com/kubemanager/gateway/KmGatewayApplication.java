package com.kubemanager.gateway;

import com.kubemanager.common.security.jwt.JwtAutoConfiguration;
import com.kubemanager.common.security.jwt.JwtTokenProvider;
import com.kubemanager.gateway.config.GatewayProperties;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.actuate.autoconfigure.security.reactive.ReactiveManagementWebSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class,
        ReactiveSecurityAutoConfiguration.class,
        ReactiveUserDetailsServiceAutoConfiguration.class,
        ReactiveManagementWebSecurityAutoConfiguration.class
})
@EnableConfigurationProperties(GatewayProperties.class)
@Import({JwtAutoConfiguration.class, JwtTokenProvider.class})
public class KmGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmGatewayApplication.class, args);
    }
}
