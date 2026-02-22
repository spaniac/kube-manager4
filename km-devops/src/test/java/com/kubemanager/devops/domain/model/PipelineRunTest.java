package com.kubemanager.devops.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PipelineRunTest {

    @Test
    void record_shouldReturnCorrectValues() {
        var now = Instant.now();
        var params = Map.of("env", "prod");
        var triggerInfo = Map.<String, Object>of("source", "webhook");
        var run = new PipelineRun(
                1L, 2L, "my-pipeline-run-abc12345",
                PipelineStatus.RUNNING, TriggerType.MANUAL,
                triggerInfo, params, now, null, null, 3L
        );

        assertThat(run.id()).isEqualTo(1L);
        assertThat(run.pipelineId()).isEqualTo(2L);
        assertThat(run.runName()).isEqualTo("my-pipeline-run-abc12345");
        assertThat(run.status()).isEqualTo(PipelineStatus.RUNNING);
        assertThat(run.triggerType()).isEqualTo(TriggerType.MANUAL);
        assertThat(run.triggerInfo()).isEqualTo(triggerInfo);
        assertThat(run.params()).isEqualTo(params);
        assertThat(run.startedAt()).isEqualTo(now);
        assertThat(run.completedAt()).isNull();
        assertThat(run.durationSeconds()).isNull();
        assertThat(run.createdBy()).isEqualTo(3L);
    }

    @Test
    void record_shouldSupportCompletedState() {
        var start = Instant.now();
        var end = start.plusSeconds(120);
        var run = new PipelineRun(
                1L, 1L, "run-123",
                PipelineStatus.SUCCEEDED, TriggerType.MANUAL,
                Map.of(), Map.of(), start, end, 120, 1L
        );

        assertThat(run.status()).isEqualTo(PipelineStatus.SUCCEEDED);
        assertThat(run.completedAt()).isEqualTo(end);
        assertThat(run.durationSeconds()).isEqualTo(120);
    }

    @Test
    void record_shouldSupportAllTriggerTypes() {
        var now = Instant.now();
        for (TriggerType trigger : TriggerType.values()) {
            var run = new PipelineRun(
                    1L, 1L, "run", PipelineStatus.RUNNING, trigger,
                    Map.of(), Map.of(), now, null, null, 1L
            );
            assertThat(run.triggerType()).isEqualTo(trigger);
        }
    }

    @Test
    void record_shouldSupportNullOptionalFields() {
        var now = Instant.now();
        var run = new PipelineRun(
                1L, 1L, "run", PipelineStatus.RUNNING, TriggerType.MANUAL,
                null, null, now, null, null, null
        );

        assertThat(run.triggerInfo()).isNull();
        assertThat(run.params()).isNull();
        assertThat(run.completedAt()).isNull();
        assertThat(run.durationSeconds()).isNull();
        assertThat(run.createdBy()).isNull();
    }
}
