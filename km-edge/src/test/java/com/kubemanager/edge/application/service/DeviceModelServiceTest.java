package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.ManageDeviceModelUseCase;
import com.kubemanager.edge.application.port.out.DeviceModelPersistencePort;
import com.kubemanager.edge.application.port.out.KubeEdgeCRDPort;
import com.kubemanager.edge.support.TestFixtures;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceModelServiceTest {

    @Mock private KubeEdgeCRDPort kubeEdgeCRDPort;
    @Mock private DeviceModelPersistencePort deviceModelPersistencePort;

    @InjectMocks
    private DeviceModelService deviceModelService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var model = TestFixtures.aDeviceModel();
        when(deviceModelPersistencePort.existsByClusterIdAndNamespaceAndModelName(
                1L, "edge-devices", "temp-model")).thenReturn(false);
        when(kubeEdgeCRDPort.createDeviceModel(eq(1L), eq("edge-devices"), any()))
                .thenReturn(model);
        when(deviceModelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new ManageDeviceModelUseCase.CreateDeviceModelCommand(
                1L, "edge-devices", "temp-model", "Temperature Sensor",
                "A temp sensor", List.of(TestFixtures.aDeviceModelProperty()), "MQTT");

        var result = deviceModelService.create(command);

        assertThat(result.name()).isEqualTo("temperature-sensor-model");
        verify(deviceModelPersistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameExists() {
        when(deviceModelPersistencePort.existsByClusterIdAndNamespaceAndModelName(
                1L, "edge-devices", "temp-model")).thenReturn(true);

        var command = new ManageDeviceModelUseCase.CreateDeviceModelCommand(
                1L, "edge-devices", "temp-model", "Temperature Sensor",
                "A temp sensor", List.of(), "MQTT");

        assertThatThrownBy(() -> deviceModelService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void list_shouldReturnModels() {
        var model = TestFixtures.aDeviceModel();
        when(kubeEdgeCRDPort.listDeviceModels(1L, "edge-devices")).thenReturn(List.of(model));

        var result = deviceModelService.list(1L, "edge-devices");

        assertThat(result).hasSize(1);
    }

    @Test
    void update_shouldUpdateModel_whenExists() {
        var model = TestFixtures.aDeviceModel();
        when(kubeEdgeCRDPort.getDeviceModel(1L, "edge-devices", "temp-model"))
                .thenReturn(Optional.of(model));
        when(kubeEdgeCRDPort.updateDeviceModel(eq(1L), eq("edge-devices"), any()))
                .thenReturn(model);
        when(deviceModelPersistencePort.findByClusterIdAndNamespaceAndModelName(
                1L, "edge-devices", "temp-model"))
                .thenReturn(Optional.empty());

        var command = new ManageDeviceModelUseCase.UpdateDeviceModelCommand(
                1L, "edge-devices", "temp-model", "Updated Name",
                "Updated desc", null, "MODBUS");

        var result = deviceModelService.update(command);

        assertThat(result).isNotNull();
    }

    @Test
    void update_shouldThrowNotFound_whenNotExists() {
        when(kubeEdgeCRDPort.getDeviceModel(1L, "edge-devices", "nonexistent"))
                .thenReturn(Optional.empty());

        var command = new ManageDeviceModelUseCase.UpdateDeviceModelCommand(
                1L, "edge-devices", "nonexistent", null, null, null, null);

        assertThatThrownBy(() -> deviceModelService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_shouldDeleteModelAndMeta() {
        var model = TestFixtures.aDeviceModel();
        when(kubeEdgeCRDPort.getDeviceModel(1L, "edge-devices", "temp-model"))
                .thenReturn(Optional.of(model));

        deviceModelService.delete(1L, "edge-devices", "temp-model");

        verify(kubeEdgeCRDPort).deleteDeviceModel(1L, "edge-devices", "temp-model");
        verify(deviceModelPersistencePort).deleteByClusterIdAndNamespaceAndModelName(
                1L, "edge-devices", "temp-model");
    }

    @Test
    void delete_shouldThrowNotFound_whenNotExists() {
        when(kubeEdgeCRDPort.getDeviceModel(1L, "edge-devices", "nonexistent"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceModelService.delete(1L, "edge-devices", "nonexistent"))
                .isInstanceOf(NotFoundException.class);
    }
}
