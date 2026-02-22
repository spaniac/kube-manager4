package com.kubemanager.appstore.application.service;

import com.kubemanager.appstore.application.port.in.InstallAppUseCase;
import com.kubemanager.appstore.application.port.in.ListReleasesUseCase;
import com.kubemanager.appstore.application.port.in.UninstallAppUseCase;
import com.kubemanager.appstore.application.port.in.UpgradeAppUseCase;
import com.kubemanager.appstore.application.port.out.AppReleasePersistencePort;
import com.kubemanager.appstore.application.port.out.AppstoreEventPort;
import com.kubemanager.appstore.application.port.out.ClusterServicePort;
import com.kubemanager.appstore.application.port.out.HelmClientPort;
import com.kubemanager.appstore.domain.event.AppInstalled;
import com.kubemanager.appstore.domain.event.AppUninstalled;
import com.kubemanager.appstore.domain.event.AppUpgraded;
import com.kubemanager.appstore.domain.exception.AppstoreErrorCode;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReleaseService implements InstallAppUseCase, UpgradeAppUseCase, UninstallAppUseCase, ListReleasesUseCase {

    private final AppReleasePersistencePort releasePersistencePort;
    private final HelmClientPort helmClientPort;
    private final ClusterServicePort clusterServicePort;
    private final AppstoreEventPort eventPort;

    @Override
    @Transactional
    public AppRelease install(InstallCommand command) {
        if (!clusterServicePort.clusterExists(command.clusterId())) {
            throw new NotFoundException(AppstoreErrorCode.CLUSTER_NOT_FOUND);
        }

        if (releasePersistencePort.existsByReleaseNameAndClusterIdAndNamespace(
                command.releaseName(), command.clusterId(), command.namespace())) {
            throw new ConflictException(AppstoreErrorCode.RELEASE_NAME_DUPLICATE);
        }

        var helmRelease = helmClientPort.install(
                command.releaseName(), command.chartName(), command.chartVersion(),
                command.clusterId(), command.namespace(), command.valuesOverride());

        var release = new AppRelease(
                null,
                command.releaseName(),
                null,
                command.chartName(),
                command.chartVersion(),
                helmRelease.appVersion(),
                command.clusterId(),
                command.namespace(),
                null,
                helmRelease.status(),
                command.valuesOverride(),
                helmRelease.revision(),
                helmRelease.notes(),
                command.installedBy(),
                helmRelease.installedAt(),
                helmRelease.updatedAt()
        );

        AppRelease saved = releasePersistencePort.save(release);
        log.info("App installed: releaseName={}, chartName={}, clusterId={}",
                saved.releaseName(), saved.chartName(), saved.clusterId());

        eventPort.publish(new AppInstalled(
                saved.releaseName(), saved.chartName(), saved.chartVersion(),
                saved.clusterId(), saved.namespace(), saved.installedBy()));

        return saved;
    }

    @Override
    @Transactional
    public AppRelease upgrade(UpgradeCommand command) {
        var existing = releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace(
                        command.releaseName(), command.clusterId(), command.namespace())
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.RELEASE_NOT_FOUND));

        String fromVersion = existing.chartVersion();

        var helmRelease = helmClientPort.upgrade(
                command.releaseName(), command.chartVersion(),
                command.clusterId(), command.namespace(), command.valuesOverride());

        var updated = new AppRelease(
                existing.id(),
                existing.releaseName(),
                existing.templateId(),
                existing.chartName(),
                command.chartVersion(),
                helmRelease.appVersion(),
                existing.clusterId(),
                existing.namespace(),
                existing.workspaceId(),
                helmRelease.status(),
                command.valuesOverride() != null ? command.valuesOverride() : existing.valuesOverride(),
                helmRelease.revision(),
                helmRelease.notes(),
                existing.installedBy(),
                existing.installedAt(),
                helmRelease.updatedAt()
        );

        AppRelease saved = releasePersistencePort.save(updated);
        log.info("App upgraded: releaseName={}, from={}, to={}",
                saved.releaseName(), fromVersion, command.chartVersion());

        eventPort.publish(new AppUpgraded(
                saved.releaseName(), saved.chartName(), fromVersion,
                command.chartVersion(), saved.clusterId(), saved.namespace(), saved.revision()));

        return saved;
    }

    @Override
    @Transactional
    public void uninstall(String releaseName, Long clusterId, String namespace) {
        var existing = releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace(
                        releaseName, clusterId, namespace)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.RELEASE_NOT_FOUND));

        helmClientPort.uninstall(releaseName, clusterId, namespace);
        releasePersistencePort.deleteById(existing.id());

        log.info("App uninstalled: releaseName={}, clusterId={}", releaseName, clusterId);

        eventPort.publish(new AppUninstalled(
                releaseName, existing.chartName(), clusterId, namespace));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AppRelease> list(PageRequest pageRequest, Long clusterId, String namespace) {
        return releasePersistencePort.findAll(pageRequest.toSpringPageable(), clusterId, namespace);
    }

    @Override
    @Transactional(readOnly = true)
    public AppRelease getByName(String releaseName, Long clusterId, String namespace) {
        return releasePersistencePort.findByReleaseNameAndClusterIdAndNamespace(
                        releaseName, clusterId, namespace)
                .orElseThrow(() -> new NotFoundException(AppstoreErrorCode.RELEASE_NOT_FOUND));
    }
}
