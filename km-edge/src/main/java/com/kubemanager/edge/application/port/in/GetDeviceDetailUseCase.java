package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeDevice;

public interface GetDeviceDetailUseCase {

    EdgeDevice getDeviceDetail(Long clusterId, String namespace, String deviceName);
}
