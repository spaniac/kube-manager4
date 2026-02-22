package com.kubemanager.appstore.application.port.out;

import com.kubemanager.appstore.domain.model.ChartRepository;

import java.util.List;
import java.util.Optional;

public interface ChartRepoPersistencePort {

    ChartRepository save(ChartRepository repo);

    Optional<ChartRepository> findById(Long id);

    List<ChartRepository> findAll();

    boolean existsByName(String name);

    void deleteById(Long id);
}
