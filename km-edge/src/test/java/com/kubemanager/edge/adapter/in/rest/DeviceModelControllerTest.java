package com.kubemanager.edge.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.edge.adapter.in.rest.dto.CreateDeviceModelRequest;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceModelResponse;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.ManageDeviceModelUseCase;
import com.kubemanager.edge.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeviceModelController 단위 테스트")
class DeviceModelControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private ManageDeviceModelUseCase manageDeviceModelUseCase;
    @Mock private EdgeRestMapper mapper;

    @InjectMocks
    private DeviceModelController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/edge/device-models - 디바이스 모델 목록을 200으로 반환한다")
    void listDeviceModels_shouldReturn200() throws Exception {
        var model = TestFixtures.aDeviceModel();
        var propDef = new DeviceModelResponse.PropertyDefinitionResponse(
                "temperature", "Temp reading", "DOUBLE", "READ_ONLY");
        var response = new DeviceModelResponse("temperature-sensor-model",
                "edge-devices", "Temperature Sensor", "A temperature sensor model",
                List.of(propDef), "MQTT");

        when(manageDeviceModelUseCase.list(1L, "edge-devices")).thenReturn(List.of(model));
        when(mapper.toDeviceModelResponse(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/edge/device-models")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("temperature-sensor-model"));
    }

    @Test
    @DisplayName("POST /api/v1/edge/device-models - 디바이스 모델 생성 시 201을 반환한다")
    void createDeviceModel_shouldReturn201() throws Exception {
        var propReq = new CreateDeviceModelRequest.PropertyDefinitionRequest(
                "temperature", "Temp reading", "DOUBLE", "READ_ONLY");
        var request = new CreateDeviceModelRequest(
                1L, "edge-devices", "temp-model", "Temperature Sensor",
                "A temperature sensor", List.of(propReq), "MQTT");

        var model = TestFixtures.aDeviceModel();
        var response = new DeviceModelResponse("temp-model", "edge-devices",
                "Temperature Sensor", "A temperature sensor",
                Collections.emptyList(), "MQTT");

        when(manageDeviceModelUseCase.create(any())).thenReturn(model);
        when(mapper.toDeviceModelResponse(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/edge/device-models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("temp-model"));
    }

    @Test
    @DisplayName("DELETE /api/v1/edge/device-models/{modelName} - 디바이스 모델 삭제 시 204를 반환한다")
    void deleteDeviceModel_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/edge/device-models/temp-model")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices"))
                .andExpect(status().isNoContent());

        verify(manageDeviceModelUseCase).delete(1L, "edge-devices", "temp-model");
    }
}
