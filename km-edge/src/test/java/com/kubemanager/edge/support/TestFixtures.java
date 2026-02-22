package com.kubemanager.edge.support;

import com.kubemanager.edge.domain.model.AccessMode;
import com.kubemanager.edge.domain.model.DeviceModel;
import com.kubemanager.edge.domain.model.DeviceModelProperty;
import com.kubemanager.edge.domain.model.DeviceProperty;
import com.kubemanager.edge.domain.model.DeviceStatus;
import com.kubemanager.edge.domain.model.EdgeDevice;
import com.kubemanager.edge.domain.model.EdgeNode;
import com.kubemanager.edge.domain.model.EdgeNodeMetadata;
import com.kubemanager.edge.domain.model.EdgeNodeSpec;
import com.kubemanager.edge.domain.model.EdgeNodeStatus;
import com.kubemanager.edge.domain.model.NodeResources;
import com.kubemanager.edge.domain.model.PropertyType;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class TestFixtures {

    public static EdgeNode anEdgeNode() {
        return new EdgeNode(
                "edge-node-01",
                "uid-001",
                new EdgeNodeStatus.Online(Instant.now()),
                "1.15.0",
                "1.28.0",
                new EdgeNodeSpec("amd64", "linux", "us-west-1", "zone-a"),
                new NodeResources("4", "8Gi", "110"),
                new NodeResources("4", "8Gi", "110"),
                Instant.now(),
                Map.of("node-role.kubernetes.io/edge", ""),
                null
        );
    }

    public static EdgeNode anEdgeNode(String name) {
        return new EdgeNode(
                name,
                "uid-" + name,
                new EdgeNodeStatus.Online(Instant.now()),
                "1.15.0",
                "1.28.0",
                new EdgeNodeSpec("amd64", "linux", "us-west-1", "zone-a"),
                new NodeResources("4", "8Gi", "110"),
                new NodeResources("4", "8Gi", "110"),
                Instant.now(),
                Map.of("node-role.kubernetes.io/edge", ""),
                null
        );
    }

    public static EdgeNode anOfflineEdgeNode() {
        return new EdgeNode(
                "edge-node-offline",
                "uid-offline",
                new EdgeNodeStatus.Offline(Instant.now(), "heartbeat timeout"),
                "1.15.0",
                "1.28.0",
                new EdgeNodeSpec("arm64", "linux", "ap-east-1", "zone-b"),
                new NodeResources("2", "4Gi", "50"),
                new NodeResources("2", "4Gi", "50"),
                Instant.now().minusSeconds(300),
                Map.of("node-role.kubernetes.io/edge", ""),
                null
        );
    }

    public static EdgeNodeMetadata anEdgeNodeMetadata() {
        return new EdgeNodeMetadata(
                1L,
                "edge-node-01",
                1L,
                "us-west-1",
                "Building A",
                "Test edge node",
                List.of("production"),
                Instant.now(),
                Instant.now()
        );
    }

    public static EdgeDevice anEdgeDevice() {
        return new EdgeDevice(
                "temperature-sensor-01",
                "uid-dev-001",
                "edge-devices",
                "temperature-sensor-model",
                "edge-node-01",
                DeviceStatus.ONLINE,
                List.of(aDeviceProperty()),
                Map.of("location", "building-a")
        );
    }

    public static EdgeDevice anEdgeDevice(String name) {
        return new EdgeDevice(
                name,
                "uid-dev-" + name,
                "edge-devices",
                "temperature-sensor-model",
                "edge-node-01",
                DeviceStatus.ONLINE,
                List.of(aDeviceProperty()),
                Map.of("location", "building-a")
        );
    }

    public static DeviceProperty aDeviceProperty() {
        return new DeviceProperty(
                "temperature",
                "25.0",
                "24.8",
                Instant.now()
        );
    }

    public static DeviceModel aDeviceModel() {
        return new DeviceModel(
                "temperature-sensor-model",
                "edge-devices",
                "Temperature Sensor",
                "A temperature sensor model",
                List.of(aDeviceModelProperty()),
                "MQTT"
        );
    }

    public static DeviceModel aDeviceModel(String name) {
        return new DeviceModel(
                name,
                "edge-devices",
                name + " Display",
                "Description for " + name,
                List.of(aDeviceModelProperty()),
                "MQTT"
        );
    }

    public static DeviceModelProperty aDeviceModelProperty() {
        return new DeviceModelProperty(
                "temperature",
                "Temperature reading",
                PropertyType.DOUBLE,
                AccessMode.READ_ONLY
        );
    }
}
