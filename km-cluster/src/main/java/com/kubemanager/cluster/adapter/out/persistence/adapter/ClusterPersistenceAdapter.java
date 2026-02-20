package com.kubemanager.cluster.adapter.out.persistence.adapter;

import com.kubemanager.cluster.adapter.out.persistence.entity.ClusterEntity;
import com.kubemanager.cluster.adapter.out.persistence.entity.ClusterLabelEntity;
import com.kubemanager.cluster.adapter.out.persistence.entity.ClusterStatusLogEntity;
import com.kubemanager.cluster.adapter.out.persistence.repository.ClusterJpaRepository;
import com.kubemanager.cluster.adapter.out.persistence.repository.ClusterStatusLogJpaRepository;
import com.kubemanager.cluster.application.port.out.ClusterPersistencePort;
import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.common.core.dto.PageResponse;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ClusterPersistenceAdapter implements ClusterPersistencePort {

    private final ClusterJpaRepository clusterRepository;
    private final ClusterStatusLogJpaRepository statusLogRepository;

    @Override
    public Cluster save(Cluster cluster) {
        ClusterEntity entity = toEntity(cluster);
        ClusterEntity saved = clusterRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Cluster> findById(Long id) {
        return clusterRepository.findActiveById(id)
                .map(this::toDomain);
    }

    @Override
    public PageResponse<Cluster> findAll(Pageable pageable, ClusterStatus status,
                                          ClusterType type, String labelKey,
                                          String labelValue, String search) {
        String searchParam = (search != null && !search.isBlank()) ? search : null;
        Page<ClusterEntity> page;

        if (labelKey != null && !labelKey.isBlank() && labelValue != null && !labelValue.isBlank()) {
            page = clusterRepository.findAllWithFiltersAndLabel(
                    status, type, searchParam, labelKey, labelValue, pageable);
        } else {
            page = clusterRepository.findAllWithFilters(status, type, searchParam, pageable);
        }

        Page<Cluster> domainPage = page.map(this::toDomain);
        return PageResponse.from(domainPage);
    }

    @Override
    public boolean existsByName(String name) {
        return clusterRepository.existsByNameAndDeletedAtIsNull(name);
    }

    @Override
    public List<Cluster> findAllActive() {
        return clusterRepository.findAllActive().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void softDelete(Long id) {
        clusterRepository.softDelete(id);
    }

    @Override
    public void saveStatusLog(Long clusterId, ClusterStatus previousStatus,
                              ClusterStatus newStatus, String reason) {
        var logEntity = ClusterStatusLogEntity.builder()
                .clusterId(clusterId)
                .previousStatus(previousStatus != null ? previousStatus.name() : null)
                .newStatus(newStatus.name())
                .reason(reason)
                .build();
        statusLogRepository.save(logEntity);
    }

    @Override
    public void saveLabels(Long clusterId, Map<String, String> labels) {
        ClusterEntity entity = clusterRepository.findActiveById(clusterId).orElseThrow();
        entity.clearLabels();
        clusterRepository.flush();
        labels.forEach(entity::addLabel);
        clusterRepository.save(entity);
    }

    @Override
    public Map<String, Long> countByStatus() {
        List<Object[]> results = clusterRepository.countByStatusGrouped();
        Map<String, Long> countMap = new HashMap<>();
        for (Object[] row : results) {
            ClusterStatus status = (ClusterStatus) row[0];
            Long count = (Long) row[1];
            countMap.put(status.name(), count);
        }
        return countMap;
    }

    @Override
    public long countTotalNodes() {
        return clusterRepository.sumNodeCount();
    }

    // --- Entity <-> Domain mapping ---

    private ClusterEntity toEntity(Cluster cluster) {
        ClusterEntity entity;
        if (cluster.id() != null) {
            entity = clusterRepository.findById(cluster.id())
                    .orElse(ClusterEntity.builder().build());
        } else {
            entity = ClusterEntity.builder().build();
        }

        entity.setName(cluster.name());
        entity.setDisplayName(cluster.displayName());
        entity.setDescription(cluster.description());
        entity.setType(cluster.type());
        entity.setConnectionType(cluster.connectionType());
        entity.setKubeconfigEncrypted(cluster.kubeconfigEncrypted());
        entity.setApiServerUrl(cluster.apiServerUrl());
        entity.setStatus(cluster.status());
        entity.setVersion(cluster.version());
        entity.setNodeCount(cluster.nodeCount());
        entity.setLastHeartbeatAt(cluster.lastHeartbeatAt());
        entity.setMetadata(cluster.metadata() != null ? cluster.metadata() : Map.of());
        entity.setCreatedBy(cluster.createdBy());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(cluster.createdAt());
        }
        entity.setUpdatedAt(cluster.updatedAt());
        entity.setDeletedAt(cluster.deletedAt());

        return entity;
    }

    private Cluster toDomain(ClusterEntity entity) {
        List<Map.Entry<String, String>> labels;
        try {
            labels = entity.getLabels() != null
                    ? entity.getLabels().stream()
                    .map(l -> (Map.Entry<String, String>) new AbstractMap.SimpleEntry<>(
                            l.getLabelKey(), l.getLabelValue()))
                    .toList()
                    : Collections.emptyList();
        } catch (Exception e) {
            labels = Collections.emptyList();
        }

        return new Cluster(
                entity.getId(),
                entity.getName(),
                entity.getDisplayName(),
                entity.getDescription(),
                entity.getType(),
                entity.getConnectionType(),
                entity.getKubeconfigEncrypted(),
                entity.getApiServerUrl(),
                entity.getStatus(),
                entity.getVersion(),
                entity.getNodeCount(),
                entity.getLastHeartbeatAt(),
                entity.getMetadata(),
                entity.getCreatedBy(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getDeletedAt(),
                entity.getVersionNum(),
                labels
        );
    }
}
