package com.kubemanager.resource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.kubemanager")
public class KmResourceApplication {

    public static void main(String[] args) {
        SpringApplication.run(KmResourceApplication.class, args);
    }
}
