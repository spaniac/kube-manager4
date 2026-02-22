package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.DeviceModel;
import com.kubemanager.edge.domain.model.DeviceModelProperty;

import java.util.List;

public interface ManageDeviceModelUseCase {

    record CreateDeviceModelCommand(
            Long clusterId,
            String namespace,
            String name,
            String displayName,
            String description,
            List<DeviceModelProperty> properties,
            String protocol
    ) {}

    record UpdateDeviceModelCommand(
            Long clusterId,
            String namespace,
            String modelName,
            String displayName,
            String description,
            List<DeviceModelProperty> properties,
            String protocol
    ) {}

    DeviceModel create(CreateDeviceModelCommand command);

    List<DeviceModel> list(Long clusterId, String namespace);

    DeviceModel update(UpdateDeviceModelCommand command);

    void delete(Long clusterId, String namespace, String modelName);
}
