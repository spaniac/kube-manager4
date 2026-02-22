package com.kubemanager.edge.application.port.out;

import com.kubemanager.edge.domain.model.DeviceModel;
import com.kubemanager.edge.domain.model.EdgeDevice;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface KubeEdgeCRDPort {

    List<EdgeDevice> listDevices(Long clusterId, String namespace);

    Optional<EdgeDevice> getDevice(Long clusterId, String namespace, String deviceName);

    EdgeDevice createDevice(Long clusterId, String namespace, String name,
                             String deviceModelRef, String edgeNodeName,
                             Map<String, String> labels);

    EdgeDevice updateDevice(Long clusterId, String namespace, String deviceName,
                             String edgeNodeName, Map<String, String> labels);

    void deleteDevice(Long clusterId, String namespace, String deviceName);

    EdgeDevice updateDesiredProperties(Long clusterId, String namespace,
                                        String deviceName, Map<String, String> desiredProperties);

    List<DeviceModel> listDeviceModels(Long clusterId, String namespace);

    Optional<DeviceModel> getDeviceModel(Long clusterId, String namespace, String modelName);

    DeviceModel createDeviceModel(Long clusterId, String namespace, DeviceModel model);

    DeviceModel updateDeviceModel(Long clusterId, String namespace, DeviceModel model);

    void deleteDeviceModel(Long clusterId, String namespace, String modelName);
}
