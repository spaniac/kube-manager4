package com.kubemanager.devops.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class PipelineTest {

    @Test
    void record_shouldReturnCorrectValues() {
        var now = Instant.now();
        var source = new PipelineSource(1L, "main", "pipeline.yaml");
        var pipeline = new Pipeline(
                1L, "my-pipeline", "My Pipeline", 2L, 3L, "default",
                PipelineType.TEKTON, source, TriggerType.MANUAL,
                PipelineStatus.SUCCEEDED, now, true, 4L, now, now, null
        );

        assertThat(pipeline.id()).isEqualTo(1L);
        assertThat(pipeline.name()).isEqualTo("my-pipeline");
        assertThat(pipeline.description()).isEqualTo("My Pipeline");
        assertThat(pipeline.workspaceId()).isEqualTo(2L);
        assertThat(pipeline.clusterId()).isEqualTo(3L);
        assertThat(pipeline.namespace()).isEqualTo("default");
        assertThat(pipeline.pipelineType()).isEqualTo(PipelineType.TEKTON);
        assertThat(pipeline.source()).isEqualTo(source);
        assertThat(pipeline.triggerType()).isEqualTo(TriggerType.MANUAL);
        assertThat(pipeline.lastRunStatus()).isEqualTo(PipelineStatus.SUCCEEDED);
        assertThat(pipeline.lastRunAt()).isEqualTo(now);
        assertThat(pipeline.isEnabled()).isTrue();
        assertThat(pipeline.createdBy()).isEqualTo(4L);
        assertThat(pipeline.createdAt()).isEqualTo(now);
        assertThat(pipeline.updatedAt()).isEqualTo(now);
        assertThat(pipeline.deletedAt()).isNull();
    }

    @Test
    void isDeleted_shouldReturnTrue_whenDeletedAtIsSet() {
        var now = Instant.now();
        var pipeline = new Pipeline(
                1L, "deleted", "desc", 1L, 1L, "default",
                PipelineType.TEKTON, null, TriggerType.MANUAL,
                null, null, true, 1L, now, now, now
        );

        assertThat(pipeline.isDeleted()).isTrue();
    }

    @Test
    void isDeleted_shouldReturnFalse_whenDeletedAtIsNull() {
        var now = Instant.now();
        var pipeline = new Pipeline(
                1L, "active", "desc", 1L, 1L, "default",
                PipelineType.TEKTON, null, TriggerType.MANUAL,
                null, null, true, 1L, now, now, null
        );

        assertThat(pipeline.isDeleted()).isFalse();
    }

    @Test
    void record_shouldSupportAllPipelineTypes() {
        var now = Instant.now();
        for (PipelineType type : PipelineType.values()) {
            var pipeline = new Pipeline(
                    1L, "p", "d", 1L, 1L, "ns",
                    type, null, TriggerType.MANUAL,
                    null, null, true, 1L, now, now, null
            );
            assertThat(pipeline.pipelineType()).isEqualTo(type);
        }
    }

    @Test
    void record_shouldSupportAllPipelineStatuses() {
        var now = Instant.now();
        for (PipelineStatus status : PipelineStatus.values()) {
            var pipeline = new Pipeline(
                    1L, "p", "d", 1L, 1L, "ns",
                    PipelineType.TEKTON, null, TriggerType.MANUAL,
                    status, now, true, 1L, now, now, null
            );
            assertThat(pipeline.lastRunStatus()).isEqualTo(status);
        }
    }

    @Test
    void record_shouldSupportNullOptionalFields() {
        var now = Instant.now();
        var pipeline = new Pipeline(
                1L, "p", null, 1L, 1L, "ns",
                PipelineType.TEKTON, null, TriggerType.MANUAL,
                null, null, true, 1L, now, now, null
        );

        assertThat(pipeline.description()).isNull();
        assertThat(pipeline.source()).isNull();
        assertThat(pipeline.lastRunStatus()).isNull();
        assertThat(pipeline.lastRunAt()).isNull();
        assertThat(pipeline.deletedAt()).isNull();
    }
}
