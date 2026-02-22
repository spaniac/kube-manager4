package com.kubemanager.appstore.support;

import com.kubemanager.appstore.domain.model.AppCategory;
import com.kubemanager.appstore.domain.model.AppRelease;
import com.kubemanager.appstore.domain.model.AppTemplate;
import com.kubemanager.appstore.domain.model.AppVersion;
import com.kubemanager.appstore.domain.model.ChartRepository;
import com.kubemanager.appstore.domain.model.ReleaseStatus;
import com.kubemanager.appstore.domain.model.RepoType;
import com.kubemanager.appstore.domain.model.SyncStatus;

import java.time.Instant;
import java.util.List;

public class TestFixtures {

    public static AppTemplate anAppTemplate() {
        return new AppTemplate(
                1L,
                1L,
                "nginx",
                "NGINX",
                "NGINX Ingress Controller",
                "https://example.com/nginx.png",
                "networking",
                "https://nginx.org",
                List.of("https://github.com/nginx/nginx"),
                List.of("nginx", "ingress", "web"),
                false,
                Instant.now(),
                Instant.now()
        );
    }

    public static AppTemplate anAppTemplate(Long id, String chartName) {
        return new AppTemplate(
                id,
                1L,
                chartName,
                chartName.toUpperCase(),
                "Description for " + chartName,
                "https://example.com/" + chartName + ".png",
                "networking",
                "https://example.com",
                List.of(),
                List.of(chartName),
                false,
                Instant.now(),
                Instant.now()
        );
    }

    public static AppVersion anAppVersion() {
        return new AppVersion(
                1L,
                1L,
                "1.0.0",
                "1.0.0",
                "# NGINX\nReadme content",
                "replicaCount: 1",
                null,
                "https://charts.example.com/nginx-1.0.0.tgz",
                "sha256:abc123",
                true,
                Instant.now()
        );
    }

    public static AppVersion anAppVersion(Long id, String chartVersion) {
        return new AppVersion(
                id,
                1L,
                chartVersion,
                chartVersion,
                "Readme for " + chartVersion,
                "replicaCount: 1",
                null,
                "https://charts.example.com/chart-" + chartVersion + ".tgz",
                "sha256:abc",
                false,
                Instant.now()
        );
    }

    public static AppRelease anAppRelease() {
        return new AppRelease(
                1L,
                "my-nginx",
                1L,
                "nginx",
                "1.0.0",
                "1.0.0",
                1L,
                "default",
                null,
                ReleaseStatus.DEPLOYED,
                "{}",
                1,
                "Install complete",
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static AppRelease anAppRelease(Long id, String releaseName) {
        return new AppRelease(
                id,
                releaseName,
                1L,
                "nginx",
                "1.0.0",
                "1.0.0",
                1L,
                "default",
                null,
                ReleaseStatus.DEPLOYED,
                "{}",
                1,
                "Install complete",
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static ChartRepository aChartRepository() {
        return new ChartRepository(
                1L,
                "bitnami",
                "https://charts.bitnami.com/bitnami",
                RepoType.HELM,
                null,
                true,
                Instant.now(),
                SyncStatus.SYNCED,
                Instant.now(),
                Instant.now()
        );
    }

    public static ChartRepository aChartRepository(Long id, String name) {
        return new ChartRepository(
                id,
                name,
                "https://charts.example.com/" + name,
                RepoType.HELM,
                null,
                true,
                null,
                SyncStatus.PENDING,
                Instant.now(),
                Instant.now()
        );
    }

    public static AppCategory anAppCategory() {
        return new AppCategory(
                1L,
                "database",
                "Database",
                "database",
                "Database applications",
                1
        );
    }

    public static AppCategory anAppCategory(Long id, String name) {
        return new AppCategory(
                id,
                name,
                name.substring(0, 1).toUpperCase() + name.substring(1),
                name,
                "Description for " + name,
                0
        );
    }
}
