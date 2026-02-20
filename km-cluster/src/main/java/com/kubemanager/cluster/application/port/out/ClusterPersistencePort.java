package com.kubemanager.cluster.application.port.out;

import com.kubemanager.cluster.domain.model.Cluster;
import com.kubemanager.cluster.domain.model.ClusterStatus;
import com.kubemanager.cluster.domain.model.ClusterType;
import com.kubemanager.common.core.dto.PageResponse;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ClusterPersistencePort {

    Cluster save(Cluster cluster);

    Optional<Cluster> findById(Long id);

    PageResponse<Cluster> findAll(org.springframework.data.domain.Pageable pageable,
                                  ClusterStatus status, ClusterType type,
                                  String labelKey, String labelValue, String search);

    boolean existsByName(String name);

    List<Cluster> findAllActive();

    void softDelete(Long id);

    void saveStatusLog(Long clusterId, ClusterStatus previousStatus,
                       ClusterStatus newStatus, String reason);

    void saveLabels(Long clusterId, Map<String, String> labels);

    Map<String, Long> countByStatus();

    long countTotalNodes();
}
