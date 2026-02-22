package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.GetDeviceDetailUseCase;
import com.kubemanager.edge.application.port.in.ListDevicesUseCase;
import com.kubemanager.edge.application.port.in.ManageDeviceUseCase;
import com.kubemanager.edge.application.port.in.UpdateDevicePropertyUseCase;
import com.kubemanager.edge.application.port.out.DevicePersistencePort;
import com.kubemanager.edge.application.port.out.EdgeEventPort;
import com.kubemanager.edge.application.port.out.KubeEdgeCRDPort;
import com.kubemanager.edge.domain.event.DeviceStatusChanged;
import com.kubemanager.edge.domain.exception.EdgeErrorCode;
import com.kubemanager.edge.domain.model.EdgeDevice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class DeviceService implements ListDevicesUseCase, GetDeviceDetailUseCase,
        ManageDeviceUseCase, UpdateDevicePropertyUseCase {

    private final KubeEdgeCRDPort kubeEdgeCRDPort;
    private final DevicePersistencePort devicePersistencePort;
    private final EdgeEventPort edgeEventPort;

    @Override
    @Transactional(readOnly = true)
    public List<EdgeDevice> listDevices(Long clusterId, String namespace) {
        return kubeEdgeCRDPort.listDevices(clusterId, namespace);
    }

    @Override
    @Transactional(readOnly = true)
    public EdgeDevice getDeviceDetail(Long clusterId, String namespace, String deviceName) {
        return kubeEdgeCRDPort.getDevice(clusterId, namespace, deviceName)
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_NOT_FOUND));
    }

    @Override
    @Transactional
    public EdgeDevice create(CreateDeviceCommand command) {
        var device = kubeEdgeCRDPort.createDevice(
                command.clusterId(),
                command.namespace(),
                command.name(),
                command.deviceModelRef(),
                command.edgeNodeName(),
                command.labels()
        );

        var meta = new DevicePersistencePort.DeviceMeta(
                null,
                command.name(),
                command.clusterId(),
                command.namespace(),
                null,
                command.edgeNodeName(),
                null,
                null,
                null,
                Collections.emptyList(),
                "UNKNOWN",
                Instant.now()
        );
        devicePersistencePort.save(meta);

        log.info("Device created: name={}, namespace={}, clusterId={}",
                command.name(), command.namespace(), command.clusterId());
        return device;
    }

    @Override
    @Transactional
    public EdgeDevice update(UpdateDeviceCommand command) {
        kubeEdgeCRDPort.getDevice(command.clusterId(), command.namespace(), command.deviceName())
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_NOT_FOUND));

        var device = kubeEdgeCRDPort.updateDevice(
                command.clusterId(),
                command.namespace(),
                command.deviceName(),
                command.edgeNodeName(),
                command.labels()
        );

        log.info("Device updated: name={}, namespace={}, clusterId={}",
                command.deviceName(), command.namespace(), command.clusterId());
        return device;
    }

    @Override
    @Transactional
    public void delete(Long clusterId, String namespace, String deviceName) {
        kubeEdgeCRDPort.getDevice(clusterId, namespace, deviceName)
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_NOT_FOUND));

        kubeEdgeCRDPort.deleteDevice(clusterId, namespace, deviceName);
        devicePersistencePort.deleteByClusterIdAndNamespaceAndDeviceName(clusterId, namespace, deviceName);

        log.info("Device deleted: name={}, namespace={}, clusterId={}", deviceName, namespace, clusterId);
    }

    @Override
    @Transactional
    public EdgeDevice updateDesiredProperties(Long clusterId, String namespace,
                                               String deviceName, Map<String, String> desiredProperties) {
        var existing = kubeEdgeCRDPort.getDevice(clusterId, namespace, deviceName)
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_NOT_FOUND));

        var updated = kubeEdgeCRDPort.updateDesiredProperties(
                clusterId, namespace, deviceName, desiredProperties);

        log.info("Device desired properties updated: name={}, namespace={}", deviceName, namespace);
        return updated;
    }
}
