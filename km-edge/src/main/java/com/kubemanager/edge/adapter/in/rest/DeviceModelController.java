package com.kubemanager.edge.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.edge.adapter.in.rest.dto.CreateDeviceModelRequest;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceModelResponse;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.ManageDeviceModelUseCase;
import com.kubemanager.edge.domain.model.AccessMode;
import com.kubemanager.edge.domain.model.DeviceModelProperty;
import com.kubemanager.edge.domain.model.PropertyType;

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

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/edge/device-models")
@RequiredArgsConstructor
public class DeviceModelController {

    private final ManageDeviceModelUseCase manageDeviceModelUseCase;
    private final EdgeRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<List<DeviceModelResponse>>> listDeviceModels(
            @RequestParam Long clusterId,
            @RequestParam(required = false, defaultValue = "default") String namespace) {

        var models = manageDeviceModelUseCase.list(clusterId, namespace);
        var response = models.stream().map(mapper::toDeviceModelResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DeviceModelResponse>> createDeviceModel(
            @Valid @RequestBody CreateDeviceModelRequest request) {

        var properties = request.properties() != null
                ? request.properties().stream().map(this::toDomainProperty).toList()
                : Collections.<DeviceModelProperty>emptyList();

        var command = new ManageDeviceModelUseCase.CreateDeviceModelCommand(
                request.clusterId(),
                request.namespace(),
                request.name(),
                request.displayName(),
                request.description(),
                properties,
                request.protocol()
        );
        var model = manageDeviceModelUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toDeviceModelResponse(model)));
    }

    @PutMapping("/{modelName}")
    public ResponseEntity<ApiResponse<DeviceModelResponse>> updateDeviceModel(
            @PathVariable String modelName,
            @RequestParam Long clusterId,
            @RequestParam String namespace,
            @Valid @RequestBody CreateDeviceModelRequest request) {

        var properties = request.properties() != null
                ? request.properties().stream().map(this::toDomainProperty).toList()
                : null;

        var command = new ManageDeviceModelUseCase.UpdateDeviceModelCommand(
                clusterId, namespace, modelName,
                request.displayName(), request.description(),
                properties, request.protocol()
        );
        var model = manageDeviceModelUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toDeviceModelResponse(model)));
    }

    @DeleteMapping("/{modelName}")
    public ResponseEntity<Void> deleteDeviceModel(
            @PathVariable String modelName,
            @RequestParam Long clusterId,
            @RequestParam String namespace) {

        manageDeviceModelUseCase.delete(clusterId, namespace, modelName);
        return ResponseEntity.noContent().build();
    }

    private DeviceModelProperty toDomainProperty(CreateDeviceModelRequest.PropertyDefinitionRequest req) {
        return new DeviceModelProperty(
                req.name(),
                req.description(),
                req.type() != null ? PropertyType.valueOf(req.type()) : PropertyType.STRING,
                req.accessMode() != null ? AccessMode.valueOf(req.accessMode()) : AccessMode.READ_ONLY
        );
    }
}
