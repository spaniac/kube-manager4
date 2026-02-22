package com.kubemanager.monitor.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.monitor.application.port.in.ManageAlertRuleUseCase;
import com.kubemanager.monitor.application.port.out.AlertRulePersistencePort;
import com.kubemanager.monitor.application.port.out.ClusterServicePort;
import com.kubemanager.monitor.application.port.out.MonitorEventPort;
import com.kubemanager.monitor.domain.model.AlertRule;
import com.kubemanager.monitor.domain.model.AlertSeverity;
import com.kubemanager.monitor.support.TestFixtures;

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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertRuleServiceTest {

    @Mock
    private AlertRulePersistencePort persistencePort;

    @Mock
    private ClusterServicePort clusterServicePort;

    @Mock
    private MonitorEventPort eventPort;

    @InjectMocks
    private AlertRuleService alertRuleService;

    @Test
    void create_shouldSucceed_whenClusterExists() {
        var command = new ManageAlertRuleUseCase.CreateAlertRuleCommand(
                "high-cpu", "High CPU", 1L,
                "avg(rate(cpu[5m])) > 0.8", AlertSeverity.WARNING,
                "5m", 1L, Map.of("team", "infra"),
                Map.of("summary", "CPU high"), 1L);
        var saved = TestFixtures.anAlertRule(1L, "high-cpu");

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(persistencePort.save(any())).thenReturn(saved);

        var result = alertRuleService.create(command);

        assertThat(result.name()).isEqualTo("high-cpu");
        verify(persistencePort).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenClusterNotExists() {
        var command = new ManageAlertRuleUseCase.CreateAlertRuleCommand(
                "rule", "desc", 99L, "expr", AlertSeverity.INFO,
                "5m", null, Map.of(), Map.of(), 1L);

        when(clusterServicePort.clusterExists(99L)).thenReturn(false);

        assertThatThrownBy(() -> alertRuleService.create(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void create_shouldUseDefaultDuration_whenDurationIsNull() {
        var command = new ManageAlertRuleUseCase.CreateAlertRuleCommand(
                "rule", "desc", 1L, "expr", AlertSeverity.WARNING,
                null, null, Map.of(), Map.of(), 1L);
        var saved = TestFixtures.anAlertRule(1L, "rule");

        when(clusterServicePort.clusterExists(1L)).thenReturn(true);
        when(persistencePort.save(any(AlertRule.class))).thenAnswer(inv -> {
            AlertRule arg = inv.getArgument(0);
            assertThat(arg.duration()).isEqualTo("5m");
            return saved;
        });

        alertRuleService.create(command);

        verify(persistencePort).save(any());
    }

    @Test
    void getById_shouldReturnAlertRule_whenExists() {
        var alertRule = TestFixtures.anAlertRule(1L, "rule");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(alertRule));

        var result = alertRuleService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("rule");
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertRuleService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var rules = List.of(TestFixtures.anAlertRule(1L, "rule1"));
        var pageResponse = new PageResponse<>(rules, 0, 20, 1L, 1, false, false);
        when(persistencePort.findAll(any(), any())).thenReturn(pageResponse);

        var pageRequest = new com.kubemanager.common.core.dto.PageRequest(1, 20, null, null);
        var result = alertRuleService.list(pageRequest, 1L);

        assertThat(result.items()).hasSize(1);
        assertThat(result.totalItems()).isEqualTo(1L);
    }

    @Test
    void update_shouldUpdateFields() {
        var existing = TestFixtures.anAlertRule(1L, "old-name");
        var command = new ManageAlertRuleUseCase.UpdateAlertRuleCommand(
                1L, "new-name", "New Description", "new_expr > 0.9",
                AlertSeverity.CRITICAL, "10m", 2L,
                Map.of("team", "platform"), Map.of("summary", "Updated"), false);

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = alertRuleService.update(command);

        assertThat(result.name()).isEqualTo("new-name");
        assertThat(result.description()).isEqualTo("New Description");
        assertThat(result.promqlExpr()).isEqualTo("new_expr > 0.9");
        assertThat(result.severity()).isEqualTo(AlertSeverity.CRITICAL);
        assertThat(result.duration()).isEqualTo("10m");
        assertThat(result.enabled()).isFalse();
    }

    @Test
    void update_shouldKeepExistingFields_whenCommandFieldsAreNull() {
        var existing = TestFixtures.anAlertRule(1L, "existing-rule");
        var command = new ManageAlertRuleUseCase.UpdateAlertRuleCommand(
                1L, null, null, null, null, null, null, null, null, true);

        when(persistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(persistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = alertRuleService.update(command);

        assertThat(result.name()).isEqualTo("existing-rule");
        assertThat(result.severity()).isEqualTo(existing.severity());
        assertThat(result.promqlExpr()).isEqualTo(existing.promqlExpr());
    }

    @Test
    void update_shouldThrowNotFound_whenAlertRuleNotExists() {
        var command = new ManageAlertRuleUseCase.UpdateAlertRuleCommand(
                99L, "name", null, null, null, null, null, null, null, true);

        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertRuleService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_shouldDeleteById_whenAlertRuleExists() {
        var alertRule = TestFixtures.anAlertRule(1L, "rule");
        when(persistencePort.findById(1L)).thenReturn(Optional.of(alertRule));

        alertRuleService.delete(1L);

        verify(persistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenAlertRuleNotExists() {
        when(persistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> alertRuleService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
