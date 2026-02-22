package com.kubemanager.devops.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.common.core.exception.ValidationException;
import com.kubemanager.devops.application.port.in.RunPipelineUseCase;
import com.kubemanager.devops.application.port.out.DevopsEventPort;
import com.kubemanager.devops.application.port.out.KubernetesLogPort;
import com.kubemanager.devops.application.port.out.KubernetesTektonPort;
import com.kubemanager.devops.application.port.out.PipelinePersistencePort;
import com.kubemanager.devops.application.port.out.PipelineRunPersistencePort;
import com.kubemanager.devops.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PipelineRunServiceTest {

    @Mock private PipelinePersistencePort pipelinePersistencePort;
    @Mock private PipelineRunPersistencePort runPersistencePort;
    @Mock private KubernetesTektonPort tektonPort;
    @Mock private KubernetesLogPort logPort;
    @Mock private DevopsEventPort eventPort;

    @InjectMocks
    private PipelineRunService pipelineRunService;

    @Test
    void run_shouldCreatePipelineRun_whenPipelineIsEnabled() {
        var pipeline = TestFixtures.aPipeline();
        var savedRun = TestFixtures.aPipelineRun();
        var command = new RunPipelineUseCase.RunPipelineCommand(1L, Map.of("IMAGE_TAG", "v1.0"), 1L);

        when(pipelinePersistencePort.findById(1L)).thenReturn(Optional.of(pipeline));
        when(tektonPort.createPipelineRun(anyLong(), anyString(), anyString(), anyMap()))
                .thenReturn("test-pipeline-run-1");
        when(runPersistencePort.save(any())).thenReturn(savedRun);
        when(pipelinePersistencePort.save(any())).thenReturn(pipeline);

        var result = pipelineRunService.run(command);

        assertThat(result).isNotNull();
        verify(tektonPort).createPipelineRun(anyLong(), anyString(), anyString(), anyMap());
        verify(runPersistencePort).save(any());
        verify(eventPort).publish(any());
    }

    @Test
    void run_shouldThrowValidation_whenPipelineIsDisabled() {
        var pipeline = TestFixtures.aDisabledPipeline();
        var command = new RunPipelineUseCase.RunPipelineCommand(1L, Map.of(), 1L);

        when(pipelinePersistencePort.findById(1L)).thenReturn(Optional.of(pipeline));

        assertThatThrownBy(() -> pipelineRunService.run(command))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void run_shouldThrowNotFound_whenPipelineNotExists() {
        var command = new RunPipelineUseCase.RunPipelineCommand(99L, Map.of(), 1L);

        when(pipelinePersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineRunService.run(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void cancel_shouldCancelPipelineRun() {
        var pipeline = TestFixtures.aPipeline();
        var run = TestFixtures.aPipelineRun();

        when(pipelinePersistencePort.findById(1L)).thenReturn(Optional.of(pipeline));
        when(runPersistencePort.findByIdAndPipelineId(1L, 1L)).thenReturn(Optional.of(run));
        when(runPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        pipelineRunService.cancel(1L, 1L);

        verify(tektonPort).cancelPipelineRun(anyLong(), anyString(), anyString());
        verify(runPersistencePort).save(any());
    }

    @Test
    void getRunById_shouldReturnRun_whenExists() {
        var run = TestFixtures.aPipelineRun();
        when(runPersistencePort.findByIdAndPipelineId(1L, 1L)).thenReturn(Optional.of(run));

        var result = pipelineRunService.getRunById(1L, 1L);

        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    void getRunById_shouldThrowNotFound_whenNotExists() {
        when(runPersistencePort.findByIdAndPipelineId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pipelineRunService.getRunById(1L, 99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listRuns_shouldReturnPageResponse() {
        var pipeline = TestFixtures.aPipeline();
        var runs = List.of(TestFixtures.aPipelineRun());
        var pageResponse = new PageResponse<>(runs, 0, 20, 1L, 1, false, false);

        when(pipelinePersistencePort.findById(1L)).thenReturn(Optional.of(pipeline));
        when(runPersistencePort.findByPipelineId(anyLong(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = pipelineRunService.listRuns(1L, pageRequest);

        assertThat(result.items()).hasSize(1);
    }
}
