package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.ManageDeviceUseCase;
import com.kubemanager.edge.application.port.out.DevicePersistencePort;
import com.kubemanager.edge.application.port.out.EdgeEventPort;
import com.kubemanager.edge.application.port.out.KubeEdgeCRDPort;
import com.kubemanager.edge.support.TestFixtures;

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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeviceServiceTest {

    @Mock private KubeEdgeCRDPort kubeEdgeCRDPort;
    @Mock private DevicePersistencePort devicePersistencePort;
    @Mock private EdgeEventPort edgeEventPort;

    @InjectMocks
    private DeviceService deviceService;

    @Test
    void listDevices_shouldReturnDeviceList() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.listDevices(1L, "edge-devices")).thenReturn(List.of(device));

        var result = deviceService.listDevices(1L, "edge-devices");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("temperature-sensor-01");
    }

    @Test
    void getDeviceDetail_shouldReturnDevice_whenExists() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "temperature-sensor-01"))
                .thenReturn(Optional.of(device));

        var result = deviceService.getDeviceDetail(1L, "edge-devices", "temperature-sensor-01");

        assertThat(result.name()).isEqualTo("temperature-sensor-01");
    }

    @Test
    void getDeviceDetail_shouldThrowNotFound_whenNotExists() {
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "nonexistent"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.getDeviceDetail(1L, "edge-devices", "nonexistent"))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void create_shouldCreateDeviceAndPersistMeta() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.createDevice(eq(1L), eq("edge-devices"), eq("sensor-01"),
                eq("temp-model"), eq("edge-node-01"), any()))
                .thenReturn(device);
        when(devicePersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new ManageDeviceUseCase.CreateDeviceCommand(
                1L, "edge-devices", "sensor-01", "temp-model", "edge-node-01", Map.of());

        var result = deviceService.create(command);

        assertThat(result).isNotNull();
        verify(devicePersistencePort).save(any());
    }

    @Test
    void update_shouldUpdateDevice_whenExists() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "sensor-01"))
                .thenReturn(Optional.of(device));
        when(kubeEdgeCRDPort.updateDevice(eq(1L), eq("edge-devices"), eq("sensor-01"), any(), any()))
                .thenReturn(device);

        var command = new ManageDeviceUseCase.UpdateDeviceCommand(
                1L, "edge-devices", "sensor-01", "edge-node-02", Map.of());

        var result = deviceService.update(command);

        assertThat(result).isNotNull();
    }

    @Test
    void update_shouldThrowNotFound_whenDeviceNotExists() {
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "nonexistent"))
                .thenReturn(Optional.empty());

        var command = new ManageDeviceUseCase.UpdateDeviceCommand(
                1L, "edge-devices", "nonexistent", null, null);

        assertThatThrownBy(() -> deviceService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void delete_shouldDeleteDeviceAndMeta() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "sensor-01"))
                .thenReturn(Optional.of(device));

        deviceService.delete(1L, "edge-devices", "sensor-01");

        verify(kubeEdgeCRDPort).deleteDevice(1L, "edge-devices", "sensor-01");
        verify(devicePersistencePort).deleteByClusterIdAndNamespaceAndDeviceName(
                1L, "edge-devices", "sensor-01");
    }

    @Test
    void updateDesiredProperties_shouldUpdateProperties() {
        var device = TestFixtures.anEdgeDevice();
        when(kubeEdgeCRDPort.getDevice(1L, "edge-devices", "sensor-01"))
                .thenReturn(Optional.of(device));
        when(kubeEdgeCRDPort.updateDesiredProperties(eq(1L), eq("edge-devices"),
                eq("sensor-01"), any()))
                .thenReturn(device);

        var result = deviceService.updateDesiredProperties(
                1L, "edge-devices", "sensor-01", Map.of("temperature", "26.0"));

        assertThat(result).isNotNull();
    }
}
