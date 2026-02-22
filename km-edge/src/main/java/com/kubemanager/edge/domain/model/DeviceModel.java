package com.kubemanager.edge.domain.model;

import java.util.List;

public record DeviceModel(
        String name,
        String namespace,
        String displayName,
        String description,
        List<DeviceModelProperty> properties,
        String protocol
) {}
