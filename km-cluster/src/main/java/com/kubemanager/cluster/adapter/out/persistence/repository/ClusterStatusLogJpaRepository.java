package com.kubemanager.cluster.adapter.out.persistence.repository;

import com.kubemanager.cluster.adapter.out.persistence.entity.ClusterStatusLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClusterStatusLogJpaRepository extends JpaRepository<ClusterStatusLogEntity, Long> {
}
