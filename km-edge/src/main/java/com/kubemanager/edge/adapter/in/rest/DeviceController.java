package com.kubemanager.edge.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.edge.adapter.in.rest.dto.CreateDeviceRequest;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceResponse;
import com.kubemanager.edge.adapter.in.rest.dto.UpdateDesiredPropertyRequest;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.GetDeviceDetailUseCase;
import com.kubemanager.edge.application.port.in.ListDevicesUseCase;
import com.kubemanager.edge.application.port.in.ManageDeviceUseCase;
import com.kubemanager.edge.application.port.in.UpdateDevicePropertyUseCase;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/edge/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final ListDevicesUseCase listDevicesUseCase;
    private final GetDeviceDetailUseCase getDeviceDetailUseCase;
    private final ManageDeviceUseCase manageDeviceUseCase;
    private final UpdateDevicePropertyUseCase updateDevicePropertyUseCase;
    private final EdgeRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DeviceResponse>>> listDevices(
            @RequestParam Long clusterId,
            @RequestParam(required = false, defaultValue = "default") String namespace) {

        var devices = listDevicesUseCase.listDevices(clusterId, namespace);
        var response = devices.stream().map(mapper::toDeviceResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @GetMapping("/{deviceName}")
    public ResponseEntity<ApiResponse<DeviceDetailResponse>> getDevice(
            @PathVariable String deviceName,
            @RequestParam Long clusterId,
            @RequestParam String namespace) {

        var device = getDeviceDetailUseCase.getDeviceDetail(clusterId, namespace, deviceName);
        return ResponseEntity.ok(ApiResponse.of(mapper.toDeviceDetailResponse(device)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DeviceDetailResponse>> createDevice(
            @Valid @RequestBody CreateDeviceRequest request) {

        var command = new ManageDeviceUseCase.CreateDeviceCommand(
                request.clusterId(),
                request.namespace(),
                request.name(),
                request.deviceModelRef(),
                request.edgeNodeName(),
                request.labels()
        );
        var device = manageDeviceUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toDeviceDetailResponse(device)));
    }

    @PutMapping("/{deviceName}")
    public ResponseEntity<ApiResponse<DeviceDetailResponse>> updateDevice(
            @PathVariable String deviceName,
            @RequestParam Long clusterId,
            @RequestParam String namespace,
            @RequestBody Map<String, Object> body) {

        String edgeNodeName = body.get("edgeNodeName") != null ? body.get("edgeNodeName").toString() : null;
        @SuppressWarnings("unchecked")
        Map<String, String> labels = body.get("labels") != null ? (Map<String, String>) body.get("labels") : null;

        var command = new ManageDeviceUseCase.UpdateDeviceCommand(
                clusterId, namespace, deviceName, edgeNodeName, labels);
        var device = manageDeviceUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toDeviceDetailResponse(device)));
    }

    @DeleteMapping("/{deviceName}")
    public ResponseEntity<Void> deleteDevice(
            @PathVariable String deviceName,
            @RequestParam Long clusterId,
            @RequestParam String namespace) {

        manageDeviceUseCase.delete(clusterId, namespace, deviceName);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{deviceName}/desired")
    public ResponseEntity<ApiResponse<DeviceDetailResponse>> updateDesiredProperties(
            @PathVariable String deviceName,
            @RequestParam Long clusterId,
            @RequestParam String namespace,
            @Valid @RequestBody UpdateDesiredPropertyRequest request) {

        var device = updateDevicePropertyUseCase.updateDesiredProperties(
                clusterId, namespace, deviceName, request.desiredProperties());
        return ResponseEntity.ok(ApiResponse.of(mapper.toDeviceDetailResponse(device)));
    }
}
