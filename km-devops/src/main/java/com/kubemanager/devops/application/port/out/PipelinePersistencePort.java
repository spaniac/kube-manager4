package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.Pipeline;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PipelinePersistencePort {

    Pipeline save(Pipeline pipeline);

    Optional<Pipeline> findById(Long id);

    PageResponse<Pipeline> findAll(Pageable pageable, Long workspaceId);

    boolean existsByNameAndWorkspaceId(String name, Long workspaceId);

    void softDelete(Long id);
}
