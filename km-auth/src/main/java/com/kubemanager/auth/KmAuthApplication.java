package com.kubemanager.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.kubemanager.auth",
        "com.kubemanager.common.web",
        "com.kubemanager.common.security",
        "com.kubemanager.common.messaging"
})
@ConfigurationPropertiesScan(basePackages = {
        "com.kubemanager.auth.config",
        "com.kubemanager.common.security.jwt"
})
public class KmAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmAuthApplication.class, args);
    }
}
