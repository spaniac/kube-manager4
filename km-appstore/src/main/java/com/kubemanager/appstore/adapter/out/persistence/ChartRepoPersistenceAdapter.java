package com.kubemanager.appstore.adapter.out.persistence;

import com.kubemanager.appstore.adapter.out.persistence.mapper.AppstorePersistenceMapper;
import com.kubemanager.appstore.adapter.out.persistence.repository.ChartRepositoryRepository;
import com.kubemanager.appstore.application.port.out.ChartRepoPersistencePort;
import com.kubemanager.appstore.domain.model.ChartRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChartRepoPersistenceAdapter implements ChartRepoPersistencePort {

    private final ChartRepositoryRepository chartRepositoryRepository;
    private final AppstorePersistenceMapper mapper;

    @Override
    public ChartRepository save(ChartRepository repo) {
        var entity = mapper.toEntity(repo);
        var saved = chartRepositoryRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<ChartRepository> findById(Long id) {
        return chartRepositoryRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<ChartRepository> findAll() {
        return chartRepositoryRepository.findAll()
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return chartRepositoryRepository.existsByName(name);
    }

    @Override
    public void deleteById(Long id) {
        chartRepositoryRepository.deleteById(id);
    }
}
