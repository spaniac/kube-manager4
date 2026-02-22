package com.kubemanager.appstore.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class AppReleaseTest {

    @Test
    void shouldCreateAppRelease() {
        var now = Instant.now();
        var release = new AppRelease(
                1L, "my-nginx", 1L, "nginx", "1.0.0", "1.0.0",
                1L, "default", null, ReleaseStatus.DEPLOYED,
                "{}", 1, "Install complete", 1L, now, now
        );

        assertThat(release.id()).isEqualTo(1L);
        assertThat(release.releaseName()).isEqualTo("my-nginx");
        assertThat(release.chartName()).isEqualTo("nginx");
        assertThat(release.chartVersion()).isEqualTo("1.0.0");
        assertThat(release.status()).isEqualTo(ReleaseStatus.DEPLOYED);
        assertThat(release.revision()).isEqualTo(1);
        assertThat(release.namespace()).isEqualTo("default");
    }

    @Test
    void releaseStatus_shouldHaveAllValues() {
        assertThat(ReleaseStatus.values()).containsExactly(
                ReleaseStatus.DEPLOYED,
                ReleaseStatus.FAILED,
                ReleaseStatus.PENDING_INSTALL,
                ReleaseStatus.PENDING_UPGRADE,
                ReleaseStatus.PENDING_ROLLBACK,
                ReleaseStatus.UNINSTALLING,
                ReleaseStatus.SUPERSEDED,
                ReleaseStatus.UNINSTALLED
        );
    }

    @Test
    void shouldSupportNullableFields() {
        var release = new AppRelease(
                null, "test-release", null, "chart", "1.0.0", null,
                1L, "default", null, ReleaseStatus.PENDING_INSTALL,
                null, 1, null, 1L, Instant.now(), Instant.now()
        );

        assertThat(release.id()).isNull();
        assertThat(release.templateId()).isNull();
        assertThat(release.appVersion()).isNull();
        assertThat(release.workspaceId()).isNull();
        assertThat(release.notes()).isNull();
    }
}
