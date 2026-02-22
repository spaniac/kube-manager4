package com.kubemanager.edge.adapter.out.persistence;

import com.kubemanager.edge.adapter.out.persistence.mapper.EdgePersistenceMapper;
import com.kubemanager.edge.adapter.out.persistence.repository.EdgeNodeMetadataRepository;
import com.kubemanager.edge.application.port.out.EdgeNodePersistencePort;
import com.kubemanager.edge.domain.model.EdgeNodeMetadata;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EdgeNodePersistenceAdapter implements EdgeNodePersistencePort {

    private final EdgeNodeMetadataRepository repository;
    private final EdgePersistenceMapper mapper;

    @Override
    public EdgeNodeMetadata save(EdgeNodeMetadata metadata) {
        var entity = mapper.toEntity(metadata);
        var saved = repository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<EdgeNodeMetadata> findByClusterIdAndNodeName(Long clusterId, String nodeName) {
        return repository.findByClusterIdAndNodeName(clusterId, nodeName)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteByClusterIdAndNodeName(Long clusterId, String nodeName) {
        repository.deleteByClusterIdAndNodeName(clusterId, nodeName);
    }
}
