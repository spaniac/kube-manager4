package com.kubemanager.edge.domain.model;

import java.util.List;
import java.util.Map;

public record EdgeDevice(
        String name,
        String uid,
        String namespace,
        String deviceModelRef,
        String edgeNodeName,
        DeviceStatus status,
        List<DeviceProperty> properties,
        Map<String, String> labels
) {}
