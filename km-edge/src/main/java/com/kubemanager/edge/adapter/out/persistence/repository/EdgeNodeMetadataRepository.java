package com.kubemanager.edge.adapter.out.persistence.repository;

import com.kubemanager.edge.adapter.out.persistence.entity.EdgeNodeMetadataEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EdgeNodeMetadataRepository extends JpaRepository<EdgeNodeMetadataEntity, Long> {

    Optional<EdgeNodeMetadataEntity> findByClusterIdAndNodeName(Long clusterId, String nodeName);

    void deleteByClusterIdAndNodeName(Long clusterId, String nodeName);
}
