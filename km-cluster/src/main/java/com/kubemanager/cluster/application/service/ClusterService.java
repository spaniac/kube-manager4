package com.kubemanager.cluster.application.service;

import com.kubemanager.cluster.application.port.in.DeregisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterKubeconfigUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterSummaryUseCase;
import com.kubemanager.cluster.application.port.in.GetClusterUseCase;
import com.kubemanager.cluster.application.port.in.ListClustersUseCase;
import com.kubemanager.cluster.application.port.in.RegisterClusterUseCase;
import com.kubemanager.cluster.application.port.in.UpdateClusterUseCase;
import com.kubemanager.cluster.application.port.out.ClusterEventPort;
import com.kubemanager.cluster.application.port.out.ClusterKubernetesPort;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.application.port.out.EncryptionPort;
import com.kubemanager.cluster.domain.event.ClusterDeregistered;
import com.kubemanager.cluster.domain.event.ClusterRegistered;
import com.kubemanager.cluster.domain.event.ClusterStatusChanged;
import com.kubemanager.cluster.domain.event.ClusterUpdated;
import com.kubemanager.cluster.domain.exception.ClusterErrorCode;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.common.core.exception.ValidationException;
import com.kubemanager.common.web.context.UserContext;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ClusterService implements RegisterClusterUseCase, DeregisterClusterUseCase,
        GetClusterUseCase, ListClustersUseCase, UpdateClusterUseCase, GetClusterSummaryUseCase,
        GetClusterKubeconfigUseCase {

    private final ClusterPersistencePort persistencePort;
    private final ClusterKubernetesPort kubernetesPort;
    private final ClusterEventPort eventPort;
    private final EncryptionPort encryptionPort;

    @Override
    @Transactional
    public Cluster register(RegisterClusterCommand command) {
        // Validate name uniqueness
        if (persistencePort.existsByName(command.name())) {
            throw new ConflictException(ClusterErrorCode.CLUSTER_NAME_DUPLICATE);
        }

        // Validate kubeconfig format
        validateKubeconfig(command.kubeconfig());

        // Test K8s connection
        var connectionResult = kubernetesPort.testConnection(command.kubeconfig());
        if (!connectionResult.success()) {
            throw new KmException(ClusterErrorCode.K8S_CONNECTION_FAILED);
        }

        // Encrypt kubeconfig
        String encryptedKubeconfig = encryptionPort.encrypt(command.kubeconfig());

        // Determine created_by from UserContext
        Long createdBy = null;
        try {
            var userContext = UserContext.current();
            if (userContext != null && userContext.userId() != null) {
                createdBy = Long.parseLong(userContext.userId());
            }
        } catch (Exception e) {
            log.debug("Could not resolve user context for created_by", e);
        }

        // Build cluster domain model
        var cluster = new Cluster(
                null,
                command.name(),
                command.displayName(),
                command.description(),
                command.type() != null ? command.type() : ClusterType.K8S,
                command.connectionType() != null ? command.connectionType() : com.kubemanager.cluster.domain.model.ClusterConnectionType.DIRECT,
                encryptedKubeconfig,
                connectionResult.apiServerUrl(),
                ClusterStatus.CONNECTED,
                connectionResult.version(),
                connectionResult.nodeCount(),
                Instant.now(),
                Collections.emptyMap(),
                createdBy,
                Instant.now(),
                Instant.now(),
                null,
                0,
                Collections.emptyList()
        );

        // Save to DB
        Cluster saved = persistencePort.save(cluster);

        // Save labels if provided
        if (command.labels() != null && !command.labels().isEmpty()) {
            persistencePort.saveLabels(saved.id(), command.labels());
        }

        // Register client in registry
        kubernetesPort.registerClient(String.valueOf(saved.id()), command.kubeconfig());

        // Log status change
        persistencePort.saveStatusLog(saved.id(), null, ClusterStatus.CONNECTED,
                "Cluster registered successfully");

        // Publish event
        eventPort.publish(new ClusterRegistered(saved.id(), saved.name()));

        log.info("Cluster registered: id={}, name={}", saved.id(), saved.name());

        // Return with labels
        return persistencePort.findById(saved.id()).orElse(saved);
    }

    @Override
    @Transactional
    public void deregister(Long clusterId) {
        var cluster = findActiveCluster(clusterId);

        // Soft delete in DB
        persistencePort.softDelete(clusterId);

        // Deregister client
        kubernetesPort.deregisterClient(String.valueOf(clusterId));

        // Log status change
        persistencePort.saveStatusLog(clusterId, cluster.status(), ClusterStatus.DISCONNECTED,
                "Cluster deregistered");

        // Publish event
        eventPort.publish(new ClusterDeregistered(clusterId, cluster.name()));

        log.info("Cluster deregistered: id={}, name={}", clusterId, cluster.name());
    }

    @Override
    @Transactional(readOnly = true)
    public Cluster getById(Long clusterId) {
        return findActiveCluster(clusterId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<Cluster> list(PageRequest pageRequest, ClusterStatus status,
                                      ClusterType type, String labelKey, String labelValue) {
        return persistencePort.findAll(
                pageRequest.toSpringPageable(), status, type,
                labelKey, labelValue, pageRequest.search()
        );
    }

    @Override
    @Transactional
    public Cluster update(UpdateClusterCommand command) {
        var cluster = findActiveCluster(command.clusterId());

        var updated = new Cluster(
                cluster.id(),
                cluster.name(),
                command.displayName() != null ? command.displayName() : cluster.displayName(),
                command.description() != null ? command.description() : cluster.description(),
                cluster.type(),
                cluster.connectionType(),
                cluster.kubeconfigEncrypted(),
                cluster.apiServerUrl(),
                cluster.status(),
                cluster.version(),
                cluster.nodeCount(),
                cluster.lastHeartbeatAt(),
                cluster.metadata(),
                cluster.createdBy(),
                cluster.createdAt(),
                Instant.now(),
                cluster.deletedAt(),
                cluster.versionNum(),
                cluster.labels()
        );

        Cluster saved = persistencePort.save(updated);

        // Update labels if provided
        if (command.labels() != null) {
            persistencePort.saveLabels(saved.id(), command.labels());
        }

        // Publish event
        eventPort.publish(new ClusterUpdated(saved.id(), saved.name()));

        log.info("Cluster updated: id={}, name={}", saved.id(), saved.name());

        return persistencePort.findById(saved.id()).orElse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ClusterSummary getSummary() {
        Map<String, Long> countByStatus = persistencePort.countByStatus();
        long totalClusters = countByStatus.values().stream().mapToLong(Long::longValue).sum();
        long connectedClusters = countByStatus.getOrDefault(ClusterStatus.CONNECTED.name(), 0L);
        long totalNodes = persistencePort.countTotalNodes();

        // Aggregate metrics from all connected clusters
        long totalPods = 0;
        long runningPods = 0;
        double cpuUsageSum = 0;
        double memUsageSum = 0;
        int metricsCount = 0;

        List<com.kubemanager.cluster.domain.model.Cluster> activeClusters = persistencePort.findAllActive();
        for (var cluster : activeClusters) {
            if (cluster.isConnected()) {
                try {
                    var metrics = kubernetesPort.getClusterMetrics(String.valueOf(cluster.id()));
                    totalPods += metrics.totalPods();
                    runningPods += metrics.runningPods();
                    cpuUsageSum += metrics.cpuUsagePercent();
                    memUsageSum += metrics.memoryUsagePercent();
                    metricsCount++;
                } catch (Exception e) {
                    log.debug("Could not get metrics for cluster {}: {}", cluster.id(), e.getMessage());
                }
            }
        }

        double avgCpuUsage = metricsCount > 0 ? cpuUsageSum / metricsCount : 0.0;
        double avgMemUsage = metricsCount > 0 ? memUsageSum / metricsCount : 0.0;

        return new ClusterSummary(totalClusters, connectedClusters, totalNodes,
                totalPods, runningPods, avgCpuUsage, avgMemUsage, countByStatus);
    }

    private Cluster findActiveCluster(Long clusterId) {
        return persistencePort.findById(clusterId)
                .filter(c -> !c.isDeleted())
                .orElseThrow(() -> new NotFoundException(ClusterErrorCode.CLUSTER_NOT_FOUND));
    }

    @Override
    @Transactional(readOnly = true)
    public String getKubeconfig(Long clusterId) {
        var cluster = findActiveCluster(clusterId);
        return encryptionPort.decrypt(cluster.kubeconfigEncrypted());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClusterKubeconfigInfo> getAllActiveKubeconfigs() {
        return persistencePort.findAllActive().stream()
                .map(cluster -> new ClusterKubeconfigInfo(
                        cluster.id(),
                        cluster.name(),
                        cluster.status().name(),
                        encryptionPort.decrypt(cluster.kubeconfigEncrypted())
                ))
                .toList();
    }

    private void validateKubeconfig(String kubeconfig) {
        if (kubeconfig == null || kubeconfig.isBlank()) {
            throw new ValidationException(ClusterErrorCode.INVALID_KUBECONFIG);
        }
        // Basic YAML validation - check for essential kubeconfig fields
        if (!kubeconfig.contains("apiVersion") || !kubeconfig.contains("clusters")
                || !kubeconfig.contains("users")) {
            throw new ValidationException(ClusterErrorCode.INVALID_KUBECONFIG);
        }
    }
}
