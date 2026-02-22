package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.devops.application.port.in.ManagePipelineUseCase;
import com.kubemanager.devops.application.port.out.PipelinePersistencePort;
import com.kubemanager.devops.domain.model.Pipeline;
import com.kubemanager.devops.domain.model.PipelineType;
import com.kubemanager.devops.domain.model.TriggerType;
import com.kubemanager.devops.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PipelineServiceTest {

    @Mock
    private PipelinePersistencePort persistencePort;

    @InjectMocks
    private PipelineService pipelineService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new ManagePipelineUseCase.CreatePipelineCommand(
                "new-pipeline", "desc", 1L, 1L, "default",
                PipelineType.TEKTON, 1L, "main", "pipeline.yaml",
                TriggerType.MANUAL, 1L);
        var saved = TestFixtures.aPipeline(1L, "new-pipeline");

        when(persistencePort.existsByNameAndWorkspaceId("new-pipeline", 1L)).thenReturn(false);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = pipelineService.create(command);

        assertThat(result.name()).isEqualTo("new-pipeline");
        verify(persistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameDuplicate() {
        var command = new ManagePipelineUseCase.CreatePipelineCommand(
                "existing", "desc", 1L, 1L, "default",
                PipelineType.TEKTON, 1L, "main", "pipeline.yaml",
                TriggerType.MANUAL, 1L);

        when(persistencePort.existsByNameAndWorkspaceId("existing", 1L)).thenReturn(true);

        assertThatThrownBy(() -> pipelineService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getById_shouldReturnPipeline_whenExists() {
        var pipeline = TestFixtures.aPipeline(1L, "pipeline");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(pipeline));

        var result = pipelineService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("pipeline");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getById_shouldThrowNotFound_whenDeleted() {
        var deleted = TestFixtures.aDeletedPipeline();
        when(persistencePort.findById(3L)).thenReturn(Optional.of(deleted));

        assertThatThrownBy(() -> pipelineService.getById(3L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var pipelines = List.of(TestFixtures.aPipeline(1L, "p1"));
        var pageResponse = new PageResponse<>(pipelines, 0, 20, 1L, 1, false, false);
        when(persistencePort.findAll(any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = pipelineService.list(pageRequest, 1L);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalItems()).isEqualTo(1L);
    }

    @Test
    void update_shouldUpdateFields() {
        var existing = TestFixtures.aPipeline(1L, "old-name");
        var command = new ManagePipelineUseCase.UpdatePipelineCommand(
                1L, "new-name", "New Description",
                2L, "develop", "new-pipeline.yaml",
                TriggerType.WEBHOOK, false);

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = pipelineService.update(command);

        assertThat(result.name()).isEqualTo("new-name");
        assertThat(result.description()).isEqualTo("New Description");
        assertThat(result.triggerType()).isEqualTo(TriggerType.WEBHOOK);
        assertThat(result.isEnabled()).isFalse();
    }

    @Test
    void update_shouldKeepExistingFields_whenCommandFieldsAreNull() {
        var existing = TestFixtures.aPipeline(1L, "existing-pipeline");
        var command = new ManagePipelineUseCase.UpdatePipelineCommand(
                1L, null, null, null, null, null, null, true);

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = pipelineService.update(command);

        assertThat(result.name()).isEqualTo("existing-pipeline");
    }

    @Test
    void update_shouldThrowNotFound_whenPipelineNotExists() {
        var command = new ManagePipelineUseCase.UpdatePipelineCommand(
                99L, "name", null, null, null, null, null, true);

        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_shouldSoftDelete_whenPipelineExists() {
        var pipeline = TestFixtures.aPipeline(1L, "pipeline");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(pipeline));

        pipelineService.delete(1L);

        verify(persistencePort).softDelete(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenPipelineNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
