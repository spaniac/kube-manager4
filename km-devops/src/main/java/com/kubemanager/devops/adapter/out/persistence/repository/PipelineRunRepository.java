package com.kubemanager.devops.adapter.out.persistence.repository;

import com.kubemanager.devops.adapter.out.persistence.entity.PipelineRunEntity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PipelineRunRepository extends JpaRepository<PipelineRunEntity, Long> {

    Page<PipelineRunEntity> findByPipelineIdOrderByStartedAtDesc(Long pipelineId, Pageable pageable);

    Optional<PipelineRunEntity> findByIdAndPipelineId(Long id, Long pipelineId);
}
