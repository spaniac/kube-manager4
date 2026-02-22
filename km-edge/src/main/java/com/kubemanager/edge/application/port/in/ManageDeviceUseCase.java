package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeDevice;

import java.util.Map;

public interface ManageDeviceUseCase {

    record CreateDeviceCommand(
            Long clusterId,
            String namespace,
            String name,
            String deviceModelRef,
            String edgeNodeName,
            Map<String, String> labels
    ) {}

    record UpdateDeviceCommand(
            Long clusterId,
            String namespace,
            String deviceName,
            String edgeNodeName,
            Map<String, String> labels
    ) {}

    EdgeDevice create(CreateDeviceCommand command);

    EdgeDevice update(UpdateDeviceCommand command);

    void delete(Long clusterId, String namespace, String deviceName);
}
