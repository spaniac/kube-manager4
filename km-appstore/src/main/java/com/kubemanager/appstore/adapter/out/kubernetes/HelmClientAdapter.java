package com.kubemanager.appstore.adapter.out.kubernetes;

import com.kubemanager.appstore.application.port.out.HelmClientPort;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.appstore.domain.model.ReleaseStatus;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Slf4j
public class HelmClientAdapter implements HelmClientPort {

    @Override
    public AppRelease install(String releaseName, String chartName, String chartVersion,
                              Long clusterId, String namespace, String valuesOverride) {
        log.info("Helm install (stub): releaseName={}, chart={}/{}, clusterId={}, namespace={}",
                releaseName, chartName, chartVersion, clusterId, namespace);

        return new AppRelease(
                null,
                releaseName,
                null,
                chartName,
                chartVersion,
                chartVersion,
                clusterId,
                namespace,
                null,
                ReleaseStatus.DEPLOYED,
                valuesOverride,
                1,
                "Install complete",
                null,
                Instant.now(),
                Instant.now()
        );
    }

    @Override
    public AppRelease upgrade(String releaseName, String chartVersion,
                              Long clusterId, String namespace, String valuesOverride) {
        log.info("Helm upgrade (stub): releaseName={}, chartVersion={}, clusterId={}, namespace={}",
                releaseName, chartVersion, clusterId, namespace);

        return new AppRelease(
                null,
                releaseName,
                null,
                null,
                chartVersion,
                chartVersion,
                clusterId,
                namespace,
                null,
                ReleaseStatus.DEPLOYED,
                valuesOverride,
                2,
                "Upgrade complete",
                null,
                Instant.now(),
                Instant.now()
        );
    }

    @Override
    public void uninstall(String releaseName, Long clusterId, String namespace) {
        log.info("Helm uninstall (stub): releaseName={}, clusterId={}, namespace={}",
                releaseName, clusterId, namespace);
    }
}
