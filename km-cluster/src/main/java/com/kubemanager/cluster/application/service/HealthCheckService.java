package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.in.HealthCheckUseCase;
import com.kubemanager.cluster.application.port.out.ClusterEventPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.application.port.out.EncryptionPort;
import com.kubemanager.cluster.domain.event.ClusterStatusChanged;
import com.kubemanager.cluster.domain.exception.ClusterErrorCode;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.common.core.exception.NotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
@Slf4j
@RequiredArgsConstructor
public class HealthCheckService implements HealthCheckUseCase {

    private final ClusterPersistencePort persistencePort;
    private final ClusterKubernetesPort kubernetesPort;
    private final ClusterEventPort eventPort;
    private final EncryptionPort encryptionPort;

    @Override
    @Transactional
    public Cluster checkHealth(Long clusterId) {
        var cluster = persistencePort.findById(clusterId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new NotFoundException(ClusterErrorCode.CLUSTER_NOT_FOUND));

        return performHealthCheck(cluster);
    }

    @Override
    public void checkAllClusters() {
        List<Cluster> activeClusters = persistencePort.findAllActive();
        if (activeClusters.isEmpty()) {
            return;
        }

        log.debug("Starting health check for {} clusters", activeClusters.size());

        // Use Virtual Threads for parallel health checks
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            activeClusters.forEach(cluster ->
                    executor.submit(() -> {
                        try {
                            performHealthCheckInTransaction(cluster);
                        } catch (Exception e) {
                            log.warn("Health check failed for cluster {}: {}",
                                    cluster.id(), e.getMessage());
                        }
                    })
            );
        }
    }

    @Transactional
    protected Cluster performHealthCheckInTransaction(Cluster cluster) {
        return performHealthCheck(cluster);
    }

    private Cluster performHealthCheck(Cluster cluster) {
        String clusterId = String.valueOf(cluster.id());
        var result = kubernetesPort.checkHealth(clusterId);

        ClusterStatus newStatus;
        String reason;

        if (result.success()) {
            newStatus = ClusterStatus.CONNECTED;
            reason = "Health check successful";
        } else {
            newStatus = ClusterStatus.DISCONNECTED;
            reason = result.errorMessage() != null ? result.errorMessage() : "Health check failed";
        }

        // Update cluster with health info
        var updatedCluster = cluster.withHealthInfo(
                newStatus,
                result.version() != null ? result.version() : cluster.version(),
                result.success() ? result.nodeCount() : cluster.nodeCount()
        );

        Cluster saved = persistencePort.save(updatedCluster);

        // Log and publish event if status changed
        if (cluster.status() != newStatus) {
            persistencePort.saveStatusLog(cluster.id(), cluster.status(), newStatus, reason);
            eventPort.publish(new ClusterStatusChanged(
                    cluster.id(), cluster.status(), newStatus, reason));
            log.info("Cluster {} status changed: {} -> {}", cluster.id(), cluster.status(), newStatus);
        }

        return saved;
    }
}
