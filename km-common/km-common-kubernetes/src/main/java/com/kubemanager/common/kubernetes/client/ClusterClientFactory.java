package com.kubemanager.common.kubernetes.client;

import io.fabric8.kubernetes.client.Config;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.KubernetesClientBuilder;
import io.fabric8.kubernetes.client.jdkhttp.JdkHttpClientFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;

@Component
@Slf4j
public class ClusterClientFactory {

    /**
     * kubeconfig 문자열로부터 KubernetesClient를 생성합니다.
     * JDK HttpClient 백엔드를 사용하여 Virtual Thread 호환.
     */
    public KubernetesClient create(String kubeConfigYaml) {
        Config config = Config.fromKubeconfig(kubeConfigYaml);
        config.setRequestTimeout(30_000);
        config.setConnectionTimeout(10_000);

        log.debug("Creating K8s client: masterUrl={}", config.getMasterUrl());

        return new KubernetesClientBuilder()
                .withConfig(config)
                .withHttpClientFactory(new JdkHttpClientFactory())
                .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
                .build();
    }

    /**
     * 클러스터 내부에서 실행 중일 때 InCluster 설정으로 생성합니다.
     */
    public KubernetesClient createInCluster() {
        return new KubernetesClientBuilder()
                .withHttpClientFactory(new JdkHttpClientFactory())
                .withTaskExecutor(Executors.newVirtualThreadPerTaskExecutor())
                .build();
    }
}
