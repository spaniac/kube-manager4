package com.kubemanager.devops.adapter.out.persistence;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.out.persistence.mapper.DevopsPersistenceMapper;
import com.kubemanager.devops.adapter.out.persistence.repository.PipelineRepository;
import com.kubemanager.devops.application.port.out.PipelinePersistencePort;
import com.kubemanager.devops.domain.model.Pipeline;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PipelinePersistenceAdapter implements PipelinePersistencePort {

    private final PipelineRepository pipelineRepository;
    private final DevopsPersistenceMapper mapper;

    @Override
    public Pipeline save(Pipeline pipeline) {
        var entity = mapper.toEntity(pipeline);
        var saved = pipelineRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Pipeline> findById(Long id) {
        return pipelineRepository.findActiveById(id)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<Pipeline> findAll(Pageable pageable, Long workspaceId) {
        var page = workspaceId != null
                ? pipelineRepository.findAllActiveByWorkspaceId(workspaceId, pageable)
                : pipelineRepository.findAllActive(pageable);
        return PageResponse.from(page.map(mapper::toDomain));
    }

    @Override
    public boolean existsByNameAndWorkspaceId(String name, Long workspaceId) {
        return pipelineRepository.existsByNameAndWorkspaceIdAndDeletedAtIsNull(name, workspaceId);
    }

    @Override
    public void softDelete(Long id) {
        pipelineRepository.softDelete(id, Instant.now());
    }
}
