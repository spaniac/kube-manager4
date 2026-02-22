package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.GetArgoCDAppsUseCase;
import com.kubemanager.devops.application.port.in.SyncArgoCDAppUseCase;
import com.kubemanager.devops.application.port.out.ArgoCDApplicationPersistencePort;
import com.kubemanager.devops.domain.exception.DevopsErrorCode;
import com.kubemanager.devops.domain.model.ArgoCDApplication;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class ArgoCDService implements GetArgoCDAppsUseCase, SyncArgoCDAppUseCase {

    private final ArgoCDApplicationPersistencePort persistencePort;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ArgoCDApplication> list(PageRequest pageRequest, Long workspaceId) {
        return persistencePort.findAll(pageRequest.toSpringPageable(), workspaceId);
    }

    @Override
    @Transactional(readOnly = true)
    public ArgoCDApplication getByName(String appName) {
        return persistencePort.findByArgocdName(appName)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.ARGOCD_APP_NOT_FOUND));
    }

    @Override
    @Transactional
    public ArgoCDApplication sync(String appName) {
        var app = persistencePort.findByArgocdName(appName)
                .orElseThrow(() -> new NotFoundException(DevopsErrorCode.ARGOCD_APP_NOT_FOUND));

        var synced = new ArgoCDApplication(
                app.id(),
                app.name(),
                app.workspaceId(),
                app.clusterId(),
                app.namespace(),
                app.argocdName(),
                app.gitRepoUrl(),
                app.gitPath(),
                "Synced",
                app.healthStatus(),
                Instant.now(),
                app.createdAt(),
                Instant.now()
        );

        ArgoCDApplication saved = persistencePort.save(synced);
        log.info("ArgoCD application synced: name={}, argocdName={}", saved.name(), saved.argocdName());
        return saved;
    }
}
