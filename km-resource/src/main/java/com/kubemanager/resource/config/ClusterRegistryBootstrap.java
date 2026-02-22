package com.kubemanager.resource.config;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import com.kubemanager.resource.adapter.out.rest.ClusterServiceClient;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Bootstraps the ClusterClientRegistry on startup by fetching
 * kubeconfigs from km-cluster service and registering K8s clients locally.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ClusterRegistryBootstrap implements ApplicationRunner {

    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY_MS = 5_000;

    private final ClusterServiceClient clusterServiceClient;
    private final ClusterClientRegistry clusterClientRegistry;

    @Override
    public void run(ApplicationArguments args) {
        log.info("Starting cluster registry bootstrap...");

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                var kubeconfigs = clusterServiceClient.getAllActiveKubeconfigs();

                if (kubeconfigs.isEmpty() && attempt < MAX_RETRIES) {
                    log.warn("No clusters returned from km-cluster (attempt {}/{}), retrying in {}ms...",
                            attempt, MAX_RETRIES, RETRY_DELAY_MS);
                    Thread.sleep(RETRY_DELAY_MS);
                    continue;
                }

                int registered = 0;
                for (var info : kubeconfigs) {
                    if (!"CONNECTED".equals(info.status())) {
                        log.debug("Skipping cluster {} (status={})", info.clusterId(), info.status());
                        continue;
                    }
                    try {
                        clusterClientRegistry.register(
                                String.valueOf(info.clusterId()), info.kubeconfig());
                        registered++;
                        log.info("Registered cluster: id={}, name={}", info.clusterId(), info.clusterName());
                    } catch (Exception e) {
                        log.warn("Failed to register cluster: id={}, name={}, error={}",
                                info.clusterId(), info.clusterName(), e.getMessage());
                    }
                }

                log.info("Cluster registry bootstrap complete: {}/{} clusters registered",
                        registered, kubeconfigs.size());
                return;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Cluster registry bootstrap interrupted");
                return;
            } catch (Exception e) {
                if (attempt < MAX_RETRIES) {
                    log.warn("Failed to bootstrap cluster registry (attempt {}/{}): {}, retrying in {}ms...",
                            attempt, MAX_RETRIES, e.getMessage(), RETRY_DELAY_MS);
                    try {
                        Thread.sleep(RETRY_DELAY_MS);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log.error("Failed to bootstrap cluster registry after {} attempts: {}",
                            MAX_RETRIES, e.getMessage());
                }
            }
        }
    }
}
