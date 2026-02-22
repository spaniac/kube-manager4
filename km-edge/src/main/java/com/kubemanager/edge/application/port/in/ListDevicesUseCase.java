package com.kubemanager.edge.application.port.in;

import com.kubemanager.edge.domain.model.EdgeDevice;

import java.util.List;

public interface ListDevicesUseCase {

    List<EdgeDevice> listDevices(Long clusterId, String namespace);
}
