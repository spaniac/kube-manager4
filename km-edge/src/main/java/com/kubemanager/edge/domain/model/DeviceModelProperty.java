package com.kubemanager.edge.domain.model;

public record DeviceModelProperty(
        String name,
        String description,
        PropertyType type,
        AccessMode accessMode
) {}
