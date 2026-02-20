package com.kubemanager.cluster.config;

import com.kubemanager.cluster.application.port.in.HealthCheckUseCase;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.application.port.out.EncryptionPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
@Slf4j
@RequiredArgsConstructor
public class SchedulingConfig {

    private final HealthCheckUseCase healthCheckUseCase;
    private final ClusterPersistencePort persistencePort;
    private final ClusterKubernetesPort kubernetesPort;
    private final EncryptionPort encryptionPort;

    /**
     * On startup, load all non-deleted clusters and register their clients.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        log.info("Loading registered clusters on startup...");
        var clusters = persistencePort.findAllActive();
        for (var cluster : clusters) {
            try {
                String kubeconfig = encryptionPort.decrypt(cluster.kubeconfigEncrypted());
                kubernetesPort.registerClient(String.valueOf(cluster.id()), kubeconfig);
                log.info("Loaded cluster: id={}, name={}", cluster.id(), cluster.name());
            } catch (Exception e) {
                log.warn("Failed to load cluster on startup: id={}, name={}, error={}",
                        cluster.id(), cluster.name(), e.getMessage());
            }
        }
        log.info("Loaded {} clusters", clusters.size());
    }

    /**
     * Periodic health check for all registered clusters.
     */
    @Scheduled(fixedRateString = "${km.cluster.health-check.interval:PT30S}")
    public void scheduledHealthCheck() {
        log.debug("Running scheduled health check for all clusters");
        healthCheckUseCase.checkAllClusters();
    }
}
