package com.kubemanager.edge.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.edge.application.port.in.ManageDeviceModelUseCase;
import com.kubemanager.edge.application.port.out.DeviceModelPersistencePort;
import com.kubemanager.edge.application.port.out.KubeEdgeCRDPort;
import com.kubemanager.edge.domain.exception.EdgeErrorCode;
import com.kubemanager.edge.domain.model.DeviceModel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DeviceModelService implements ManageDeviceModelUseCase {

    private final KubeEdgeCRDPort kubeEdgeCRDPort;
    private final DeviceModelPersistencePort deviceModelPersistencePort;

    @Override
    @Transactional
    public DeviceModel create(CreateDeviceModelCommand command) {
        if (deviceModelPersistencePort.existsByClusterIdAndNamespaceAndModelName(
                command.clusterId(), command.namespace(), command.name())) {
            throw new ConflictException(EdgeErrorCode.DEVICE_MODEL_NAME_DUPLICATE);
        }

        var model = new DeviceModel(
                command.name(),
                command.namespace(),
                command.displayName(),
                command.description(),
                command.properties(),
                command.protocol()
        );

        var created = kubeEdgeCRDPort.createDeviceModel(command.clusterId(), command.namespace(), model);

        var meta = new DeviceModelPersistencePort.DeviceModelMeta(
                null,
                command.name(),
                command.clusterId(),
                command.namespace(),
                command.displayName(),
                command.description(),
                command.protocol(),
                command.properties() != null ? command.properties().size() : 0
        );
        deviceModelPersistencePort.save(meta);

        log.info("DeviceModel created: name={}, namespace={}, clusterId={}",
                command.name(), command.namespace(), command.clusterId());
        return created;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeviceModel> list(Long clusterId, String namespace) {
        return kubeEdgeCRDPort.listDeviceModels(clusterId, namespace);
    }

    @Override
    @Transactional
    public DeviceModel update(UpdateDeviceModelCommand command) {
        kubeEdgeCRDPort.getDeviceModel(command.clusterId(), command.namespace(), command.modelName())
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_MODEL_NOT_FOUND));

        var model = new DeviceModel(
                command.modelName(),
                command.namespace(),
                command.displayName(),
                command.description(),
                command.properties(),
                command.protocol()
        );

        var updated = kubeEdgeCRDPort.updateDeviceModel(command.clusterId(), command.namespace(), model);

        deviceModelPersistencePort.findByClusterIdAndNamespaceAndModelName(
                command.clusterId(), command.namespace(), command.modelName()
        ).ifPresent(meta -> {
            var updatedMeta = new DeviceModelPersistencePort.DeviceModelMeta(
                    meta.id(),
                    meta.modelName(),
                    meta.clusterId(),
                    meta.namespace(),
                    command.displayName() != null ? command.displayName() : meta.displayName(),
                    command.description() != null ? command.description() : meta.description(),
                    command.protocol() != null ? command.protocol() : meta.protocol(),
                    command.properties() != null ? command.properties().size() : meta.propertyCount()
            );
            deviceModelPersistencePort.save(updatedMeta);
        });

        log.info("DeviceModel updated: name={}, namespace={}, clusterId={}",
                command.modelName(), command.namespace(), command.clusterId());
        return updated;
    }

    @Override
    @Transactional
    public void delete(Long clusterId, String namespace, String modelName) {
        kubeEdgeCRDPort.getDeviceModel(clusterId, namespace, modelName)
                .orElseThrow(() -> new NotFoundException(EdgeErrorCode.DEVICE_MODEL_NOT_FOUND));

        kubeEdgeCRDPort.deleteDeviceModel(clusterId, namespace, modelName);
        deviceModelPersistencePort.deleteByClusterIdAndNamespaceAndModelName(clusterId, namespace, modelName);

        log.info("DeviceModel deleted: name={}, namespace={}, clusterId={}", modelName, namespace, clusterId);
    }
}
