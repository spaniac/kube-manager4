package com.kubemanager.monitor.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AlertRuleTest {

    @Test
    void record_shouldReturnCorrectValues() {
        var now = Instant.now();
        var labels = Map.of("team", "infra");
        var annotations = Map.of("summary", "High CPU");
        var alertRule = new AlertRule(
                1L, "high-cpu", "High CPU Alert", 2L,
                "avg(rate(cpu[5m])) > 0.8", AlertSeverity.CRITICAL,
                "5m", 3L, labels, annotations, true, 4L, now, now
        );

        assertThat(alertRule.id()).isEqualTo(1L);
        assertThat(alertRule.name()).isEqualTo("high-cpu");
        assertThat(alertRule.description()).isEqualTo("High CPU Alert");
        assertThat(alertRule.clusterId()).isEqualTo(2L);
        assertThat(alertRule.promqlExpr()).isEqualTo("avg(rate(cpu[5m])) > 0.8");
        assertThat(alertRule.severity()).isEqualTo(AlertSeverity.CRITICAL);
        assertThat(alertRule.duration()).isEqualTo("5m");
        assertThat(alertRule.channelId()).isEqualTo(3L);
        assertThat(alertRule.labels()).isEqualTo(labels);
        assertThat(alertRule.annotations()).isEqualTo(annotations);
        assertThat(alertRule.enabled()).isTrue();
        assertThat(alertRule.createdBy()).isEqualTo(4L);
        assertThat(alertRule.createdAt()).isEqualTo(now);
        assertThat(alertRule.updatedAt()).isEqualTo(now);
    }

    @Test
    void record_shouldSupportAllSeverityLevels() {
        var now = Instant.now();
        for (AlertSeverity severity : AlertSeverity.values()) {
            var rule = new AlertRule(1L, "rule", "desc", 1L, "expr",
                    severity, "5m", null, Map.of(), Map.of(), true, 1L, now, now);
            assertThat(rule.severity()).isEqualTo(severity);
        }
    }

    @Test
    void record_shouldSupportDisabledState() {
        var now = Instant.now();
        var rule = new AlertRule(1L, "rule", "desc", 1L, "expr",
                AlertSeverity.INFO, "5m", null, Map.of(), Map.of(), false, 1L, now, now);
        assertThat(rule.enabled()).isFalse();
    }

    @Test
    void record_shouldSupportNullOptionalFields() {
        var now = Instant.now();
        var rule = new AlertRule(1L, "rule", null, 1L, "expr",
                AlertSeverity.WARNING, null, null, null, null, true, 1L, now, now);
        assertThat(rule.description()).isNull();
        assertThat(rule.duration()).isNull();
        assertThat(rule.channelId()).isNull();
        assertThat(rule.labels()).isNull();
        assertThat(rule.annotations()).isNull();
    }
}
