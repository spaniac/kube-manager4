package com.kubemanager.cluster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.kubemanager.cluster",
        "com.kubemanager.common.web",
        "com.kubemanager.common.security",
        "com.kubemanager.common.kubernetes"
})
@ConfigurationPropertiesScan(basePackages = {
        "com.kubemanager.cluster.config",
        "com.kubemanager.common.security.jwt"
})
public class KmClusterApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmClusterApplication.class, args);
    }
}
