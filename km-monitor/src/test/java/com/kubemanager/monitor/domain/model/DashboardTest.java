package com.kubemanager.monitor.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DashboardTest {

    @Test
    void isDeleted_returnsFalse_whenDeletedAtIsNull() {
        var dashboard = new Dashboard(1L, "dash", "Desc", 1L, false,
                Collections.emptyList(), 1L, Instant.now(), Instant.now(), null);
        assertThat(dashboard.isDeleted()).isFalse();
    }

    @Test
    void isDeleted_returnsTrue_whenDeletedAtIsSet() {
        var dashboard = new Dashboard(1L, "dash", "Desc", 1L, false,
                Collections.emptyList(), 1L, Instant.now(), Instant.now(), Instant.now());
        assertThat(dashboard.isDeleted()).isTrue();
    }

    @Test
    void record_shouldReturnCorrectValues() {
        var now = Instant.now();
        var panel = new DashboardPanel(1L, "key", "Title", PanelType.LINE_CHART,
                "query", new PanelPosition(0, 0, 6, 4), null, 0);
        var dashboard = new Dashboard(1L, "my-dash", "My Dashboard", 2L, true,
                List.of(panel), 3L, now, now, null);

        assertThat(dashboard.id()).isEqualTo(1L);
        assertThat(dashboard.name()).isEqualTo("my-dash");
        assertThat(dashboard.description()).isEqualTo("My Dashboard");
        assertThat(dashboard.clusterId()).isEqualTo(2L);
        assertThat(dashboard.isDefault()).isTrue();
        assertThat(dashboard.panels()).hasSize(1);
        assertThat(dashboard.createdBy()).isEqualTo(3L);
        assertThat(dashboard.createdAt()).isEqualTo(now);
        assertThat(dashboard.updatedAt()).isEqualTo(now);
        assertThat(dashboard.deletedAt()).isNull();
    }

    @Test
    void record_shouldSupportNullPanels() {
        var dashboard = new Dashboard(1L, "dash", "Desc", 1L, false,
                null, 1L, Instant.now(), Instant.now(), null);
        assertThat(dashboard.panels()).isNull();
        assertThat(dashboard.isDeleted()).isFalse();
    }
}
