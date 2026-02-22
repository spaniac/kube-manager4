package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.devops.domain.model.ArgoCDApplication;

import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ArgoCDApplicationPersistencePort {

    ArgoCDApplication save(ArgoCDApplication application);

    Optional<ArgoCDApplication> findById(Long id);

    Optional<ArgoCDApplication> findByArgocdName(String argocdName);

    PageResponse<ArgoCDApplication> findAll(Pageable pageable, Long workspaceId);
}
