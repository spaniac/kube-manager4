package com.kubemanager.edge.adapter.in.rest.mapper;

import com.kubemanager.edge.adapter.in.rest.dto.CloudStreamStatusResponse;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceModelResponse;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceResponse;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.EdgeNodeResponse;
import com.kubemanager.edge.adapter.in.rest.dto.OnboardResponse;
import com.kubemanager.edge.application.port.in.GetCloudStreamStatusUseCase;
import com.kubemanager.edge.application.port.in.OnboardEdgeNodeUseCase;
import com.kubemanager.edge.domain.model.DeviceModel;
import com.kubemanager.edge.domain.model.DeviceModelProperty;
import com.kubemanager.edge.domain.model.DeviceProperty;
import com.kubemanager.edge.domain.model.EdgeDevice;
import com.kubemanager.edge.domain.model.EdgeNode;
import com.kubemanager.edge.domain.model.EdgeNodeStatus;

import org.mapstruct.Mapper;

import java.util.Collections;
import java.util.List;

@Mapper(componentModel = "spring")
public interface EdgeRestMapper {

    default EdgeNodeResponse toNodeResponse(EdgeNode node) {
        if (node == null) return null;
        String statusStr = mapStatus(node.status());
        return new EdgeNodeResponse(
                node.name(),
                node.uid(),
                statusStr,
                node.edgeCoreVersion(),
                node.kubeletVersion(),
                node.spec() != null ? node.spec().architecture() : null,
                node.spec() != null ? node.spec().os() : null,
                node.spec() != null ? node.spec().region() : null,
                node.spec() != null ? node.spec().location() : null,
                node.lastHeartbeat(),
                node.labels()
        );
    }

    default EdgeNodeDetailResponse toNodeDetailResponse(EdgeNode node) {
        if (node == null) return null;
        String statusStr = mapStatus(node.status());
        return new EdgeNodeDetailResponse(
                node.name(),
                node.uid(),
                statusStr,
                node.edgeCoreVersion(),
                node.kubeletVersion(),
                node.spec() != null ? node.spec().architecture() : null,
                node.spec() != null ? node.spec().os() : null,
                node.spec() != null ? node.spec().region() : null,
                node.spec() != null ? node.spec().location() : null,
                node.allocatable() != null
                        ? new EdgeNodeDetailResponse.ResourcesResponse(
                                node.allocatable().cpu(), node.allocatable().memory(), node.allocatable().pods())
                        : null,
                node.capacity() != null
                        ? new EdgeNodeDetailResponse.ResourcesResponse(
                                node.capacity().cpu(), node.capacity().memory(), node.capacity().pods())
                        : null,
                node.lastHeartbeat(),
                node.labels()
        );
    }

    default OnboardResponse toOnboardResponse(OnboardEdgeNodeUseCase.OnboardResult result) {
        if (result == null) return null;
        return new OnboardResponse(
                result.token(),
                result.expiresAt(),
                result.cloudCoreAddress(),
                result.installCommand(),
                result.nodeName()
        );
    }

    default DeviceResponse toDeviceResponse(EdgeDevice device) {
        if (device == null) return null;
        return new DeviceResponse(
                device.name(),
                device.uid(),
                device.namespace(),
                device.deviceModelRef(),
                device.edgeNodeName(),
                device.status() != null ? device.status().name() : null,
                device.labels()
        );
    }

    default DeviceDetailResponse toDeviceDetailResponse(EdgeDevice device) {
        if (device == null) return null;
        List<DeviceDetailResponse.PropertyResponse> props = device.properties() != null
                ? device.properties().stream().map(this::toPropertyResponse).toList()
                : Collections.emptyList();
        return new DeviceDetailResponse(
                device.name(),
                device.uid(),
                device.namespace(),
                device.deviceModelRef(),
                device.edgeNodeName(),
                device.status() != null ? device.status().name() : null,
                props,
                device.labels()
        );
    }

    default DeviceDetailResponse.PropertyResponse toPropertyResponse(DeviceProperty prop) {
        if (prop == null) return null;
        return new DeviceDetailResponse.PropertyResponse(
                prop.name(), prop.desired(), prop.reported(), prop.reportedAt());
    }

    default DeviceModelResponse toDeviceModelResponse(DeviceModel model) {
        if (model == null) return null;
        List<DeviceModelResponse.PropertyDefinitionResponse> props = model.properties() != null
                ? model.properties().stream().map(this::toPropertyDefResponse).toList()
                : Collections.emptyList();
        return new DeviceModelResponse(
                model.name(),
                model.namespace(),
                model.displayName(),
                model.description(),
                props,
                model.protocol()
        );
    }

    default DeviceModelResponse.PropertyDefinitionResponse toPropertyDefResponse(DeviceModelProperty prop) {
        if (prop == null) return null;
        return new DeviceModelResponse.PropertyDefinitionResponse(
                prop.name(),
                prop.description(),
                prop.type() != null ? prop.type().name() : null,
                prop.accessMode() != null ? prop.accessMode().name() : null
        );
    }

    default CloudStreamStatusResponse toCloudStreamResponse(GetCloudStreamStatusUseCase.CloudStreamStatus status) {
        if (status == null) return null;
        return new CloudStreamStatusResponse(
                status.connected(),
                status.cloudCoreAddress(),
                status.connectedNodes(),
                status.totalNodes()
        );
    }

    default String mapStatus(EdgeNodeStatus status) {
        if (status == null) return "UNKNOWN";
        return switch (status) {
            case EdgeNodeStatus.Online __ -> "ONLINE";
            case EdgeNodeStatus.Offline __ -> "OFFLINE";
            case EdgeNodeStatus.Unknown __ -> "UNKNOWN";
        };
    }
}
