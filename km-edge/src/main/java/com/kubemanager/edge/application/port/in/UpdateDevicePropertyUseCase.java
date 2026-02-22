package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeDevice;

import java.util.Map;

public interface UpdateDevicePropertyUseCase {

    EdgeDevice updateDesiredProperties(Long clusterId, String namespace,
                                        String deviceName, Map<String, String> desiredProperties);
}
