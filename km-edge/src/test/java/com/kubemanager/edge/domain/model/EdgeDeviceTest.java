package com.kubemanager.edge.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EdgeDeviceTest {

    @Test
    void shouldCreateEdgeDevice() {
        var property = new DeviceProperty("temperature", "25.0", "24.8", Instant.now());
        var device = new EdgeDevice(
                "sensor-01", "uid-01", "edge-devices",
                "temp-model", "edge-node-01",
                DeviceStatus.ONLINE, List.of(property),
                Map.of("location", "room-101")
        );

        assertThat(device.name()).isEqualTo("sensor-01");
        assertThat(device.status()).isEqualTo(DeviceStatus.ONLINE);
        assertThat(device.properties()).hasSize(1);
        assertThat(device.properties().get(0).name()).isEqualTo("temperature");
    }

    @Test
    void shouldCreateDeviceModel() {
        var prop = new DeviceModelProperty("temperature", "Temp reading",
                PropertyType.DOUBLE, AccessMode.READ_ONLY);
        var model = new DeviceModel(
                "temp-model", "edge-devices", "Temperature Sensor",
                "A temperature sensor", List.of(prop), "MQTT"
        );

        assertThat(model.name()).isEqualTo("temp-model");
        assertThat(model.protocol()).isEqualTo("MQTT");
        assertThat(model.properties()).hasSize(1);
        assertThat(model.properties().get(0).type()).isEqualTo(PropertyType.DOUBLE);
        assertThat(model.properties().get(0).accessMode()).isEqualTo(AccessMode.READ_ONLY);
    }

    @Test
    void deviceStatus_shouldHaveAllValues() {
        assertThat(DeviceStatus.values()).containsExactly(
                DeviceStatus.ONLINE, DeviceStatus.OFFLINE, DeviceStatus.UNKNOWN);
    }

    @Test
    void propertyType_shouldHaveAllValues() {
        assertThat(PropertyType.values()).containsExactly(
                PropertyType.INT, PropertyType.DOUBLE, PropertyType.STRING, PropertyType.BOOLEAN);
    }

    @Test
    void accessMode_shouldHaveAllValues() {
        assertThat(AccessMode.values()).containsExactly(
                AccessMode.READ_ONLY, AccessMode.READ_WRITE);
    }

    @Test
    void deviceProperty_shouldHoldDesiredAndReported() {
        var now = Instant.now();
        var prop = new DeviceProperty("humidity", "60.0", "58.5", now);

        assertThat(prop.name()).isEqualTo("humidity");
        assertThat(prop.desired()).isEqualTo("60.0");
        assertThat(prop.reported()).isEqualTo("58.5");
        assertThat(prop.reportedAt()).isEqualTo(now);
    }
}
