package com.kubemanager.cluster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.security.servlet.ManagementWebSecurityAutoConfiguration;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,
        UserDetailsServiceAutoConfiguration.class,
        ManagementWebSecurityAutoConfiguration.class
})
@ComponentScan(basePackages = {
        "com.kubemanager.cluster",
        "com.kubemanager.common.web",
        "com.kubemanager.common.security",
        "com.kubemanager.common.kubernetes",
        "com.kubemanager.common.messaging"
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
