package com.kubemanager.devops.adapter.out.persistence;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.adapter.out.persistence.mapper.DevopsPersistenceMapper;
import com.kubemanager.devops.adapter.out.persistence.repository.PipelineRunRepository;
import com.kubemanager.devops.application.port.out.PipelineRunPersistencePort;
import com.kubemanager.devops.domain.model.PipelineRun;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PipelineRunPersistenceAdapter implements PipelineRunPersistencePort {

    private final PipelineRunRepository pipelineRunRepository;
    private final DevopsPersistenceMapper mapper;

    @Override
    public PipelineRun save(PipelineRun pipelineRun) {
        var entity = mapper.toEntity(pipelineRun);
        var saved = pipelineRunRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<PipelineRun> findById(Long id) {
        return pipelineRunRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<PipelineRun> findByIdAndPipelineId(Long id, Long pipelineId) {
        return pipelineRunRepository.findByIdAndPipelineId(id, pipelineId)
                .map(mapper::toDomain);
    }

    @Override
    public PageResponse<PipelineRun> findByPipelineId(Long pipelineId, Pageable pageable) {
        var page = pipelineRunRepository.findByPipelineIdOrderByStartedAtDesc(pipelineId, pageable);
        return PageResponse.from(page.map(mapper::toDomain));
    }
}
