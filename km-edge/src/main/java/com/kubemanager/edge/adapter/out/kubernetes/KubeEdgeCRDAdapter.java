package com.kubemanager.edge.adapter.out.kubernetes;

import com.kubemanager.edge.application.port.out.KubeEdgeCRDPort;
import com.kubemanager.edge.domain.model.AccessMode;
import com.kubemanager.edge.domain.model.DeviceModel;
import com.kubemanager.edge.domain.model.DeviceModelProperty;
import com.kubemanager.edge.domain.model.DeviceProperty;
import com.kubemanager.edge.domain.model.DeviceStatus;
import com.kubemanager.edge.domain.model.EdgeDevice;
import com.kubemanager.edge.domain.model.PropertyType;

import com.kubemanager.common.kubernetes.client.ClusterClientRegistry;
import io.fabric8.kubernetes.api.model.GenericKubernetesResource;
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceList;
import io.fabric8.kubernetes.client.KubernetesClient;
import io.fabric8.kubernetes.client.dsl.MixedOperation;
import io.fabric8.kubernetes.client.dsl.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@Slf4j
@RequiredArgsConstructor
public class KubeEdgeCRDAdapter implements KubeEdgeCRDPort {

    private static final String DEVICE_GROUP = "devices.kubeedge.io";
    private static final String DEVICE_VERSION = "v1beta1";
    private static final String DEVICE_PLURAL = "devices";
    private static final String DEVICE_MODEL_PLURAL = "devicemodels";

    private final ClusterClientRegistry clusterClientRegistry;

    @Override
    public List<EdgeDevice> listDevices(Long clusterId, String namespace) {
        try {
            var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
            var resources = deviceClient(client).inNamespace(namespace).list().getItems();
            return resources.stream().map(this::toEdgeDevice).toList();
        } catch (io.fabric8.kubernetes.client.KubernetesClientException e) {
            log.debug("KubeEdge CRD not available on cluster {}: {}", clusterId, e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<EdgeDevice> getDevice(Long clusterId, String namespace, String deviceName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var resource = deviceClient(client).inNamespace(namespace).withName(deviceName).get();
        if (resource == null) return Optional.empty();
        return Optional.of(toEdgeDevice(resource));
    }

    @Override
    public EdgeDevice createDevice(Long clusterId, String namespace, String name,
                                    String deviceModelRef, String edgeNodeName,
                                    Map<String, String> labels) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var resource = new GenericKubernetesResource();
        resource.setApiVersion(DEVICE_GROUP + "/" + DEVICE_VERSION);
        resource.setKind("Device");
        resource.getMetadata().setName(name);
        resource.getMetadata().setNamespace(namespace);
        if (labels != null) resource.getMetadata().setLabels(labels);
        resource.setAdditionalProperty("spec", Map.of(
                "deviceModelRef", Map.of("name", deviceModelRef),
                "nodeName", edgeNodeName
        ));

        var created = deviceClient(client).inNamespace(namespace).resource(resource).create();
        log.info("KubeEdge Device CRD created: {}/{}", namespace, name);
        return toEdgeDevice(created);
    }

    @Override
    public EdgeDevice updateDevice(Long clusterId, String namespace, String deviceName,
                                    String edgeNodeName, Map<String, String> labels) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var existing = deviceClient(client).inNamespace(namespace).withName(deviceName).get();
        if (existing == null) return null;
        if (labels != null) existing.getMetadata().setLabels(labels);

        var updated = deviceClient(client).inNamespace(namespace).resource(existing).update();
        return toEdgeDevice(updated);
    }

    @Override
    public void deleteDevice(Long clusterId, String namespace, String deviceName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        deviceClient(client).inNamespace(namespace).withName(deviceName).delete();
        log.info("KubeEdge Device CRD deleted: {}/{}", namespace, deviceName);
    }

    @Override
    public EdgeDevice updateDesiredProperties(Long clusterId, String namespace,
                                               String deviceName, Map<String, String> desiredProperties) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var existing = deviceClient(client).inNamespace(namespace).withName(deviceName).get();
        if (existing == null) return null;

        var updated = deviceClient(client).inNamespace(namespace).resource(existing).update();
        return toEdgeDevice(updated);
    }

    @Override
    public List<DeviceModel> listDeviceModels(Long clusterId, String namespace) {
        try {
            var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
            var resources = deviceModelClient(client).inNamespace(namespace).list().getItems();
            return resources.stream().map(this::toDeviceModel).toList();
        } catch (io.fabric8.kubernetes.client.KubernetesClientException e) {
            log.debug("KubeEdge CRD not available on cluster {}: {}", clusterId, e.getMessage());
            return Collections.emptyList();
        }
    }

    @Override
    public Optional<DeviceModel> getDeviceModel(Long clusterId, String namespace, String modelName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var resource = deviceModelClient(client).inNamespace(namespace).withName(modelName).get();
        if (resource == null) return Optional.empty();
        return Optional.of(toDeviceModel(resource));
    }

    @Override
    public DeviceModel createDeviceModel(Long clusterId, String namespace, DeviceModel model) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var resource = new GenericKubernetesResource();
        resource.setApiVersion(DEVICE_GROUP + "/" + DEVICE_VERSION);
        resource.setKind("DeviceModel");
        resource.getMetadata().setName(model.name());
        resource.getMetadata().setNamespace(namespace);

        var created = deviceModelClient(client).inNamespace(namespace).resource(resource).create();
        log.info("KubeEdge DeviceModel CRD created: {}/{}", namespace, model.name());
        return toDeviceModel(created);
    }

    @Override
    public DeviceModel updateDeviceModel(Long clusterId, String namespace, DeviceModel model) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        var existing = deviceModelClient(client).inNamespace(namespace).withName(model.name()).get();
        if (existing == null) return null;

        var updated = deviceModelClient(client).inNamespace(namespace).resource(existing).update();
        return toDeviceModel(updated);
    }

    @Override
    public void deleteDeviceModel(Long clusterId, String namespace, String modelName) {
        var client = clusterClientRegistry.getClient(String.valueOf(clusterId));
        deviceModelClient(client).inNamespace(namespace).withName(modelName).delete();
        log.info("KubeEdge DeviceModel CRD deleted: {}/{}", namespace, modelName);
    }

    private MixedOperation<GenericKubernetesResource, GenericKubernetesResourceList,
            Resource<GenericKubernetesResource>> deviceClient(KubernetesClient client) {
        return client.genericKubernetesResources(DEVICE_GROUP + "/" + DEVICE_VERSION, DEVICE_PLURAL);
    }

    private MixedOperation<GenericKubernetesResource, GenericKubernetesResourceList,
            Resource<GenericKubernetesResource>> deviceModelClient(KubernetesClient client) {
        return client.genericKubernetesResources(DEVICE_GROUP + "/" + DEVICE_VERSION, DEVICE_MODEL_PLURAL);
    }

    private EdgeDevice toEdgeDevice(GenericKubernetesResource resource) {
        var meta = resource.getMetadata();
        return new EdgeDevice(
                meta.getName(),
                meta.getUid(),
                meta.getNamespace(),
                null,
                null,
                DeviceStatus.UNKNOWN,
                Collections.emptyList(),
                meta.getLabels() != null ? meta.getLabels() : Collections.emptyMap()
        );
    }

    private DeviceModel toDeviceModel(GenericKubernetesResource resource) {
        var meta = resource.getMetadata();
        return new DeviceModel(
                meta.getName(),
                meta.getNamespace(),
                null,
                null,
                Collections.emptyList(),
                null
        );
    }
}
