package com.kubemanager.edge.adapter.in.rest.dto;

import java.util.Map;

public record DeviceResponse(
        String name,
        String uid,
        String namespace,
        String deviceModelRef,
        String edgeNodeName,
        String status,
        Map<String, String> labels
) {}
