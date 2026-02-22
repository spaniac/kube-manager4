package com.kubemanager.edge.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.kubemanager.edge.adapter.in.rest.dto.CreateDeviceRequest;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceDetailResponse;
import com.kubemanager.edge.adapter.in.rest.dto.DeviceResponse;
import com.kubemanager.edge.adapter.in.rest.dto.UpdateDesiredPropertyRequest;
import com.kubemanager.edge.adapter.in.rest.mapper.EdgeRestMapper;
import com.kubemanager.edge.application.port.in.GetDeviceDetailUseCase;
import com.kubemanager.edge.application.port.in.ListDevicesUseCase;
import com.kubemanager.edge.application.port.in.ManageDeviceUseCase;
import com.kubemanager.edge.application.port.in.UpdateDevicePropertyUseCase;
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

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("DeviceController 단위 테스트")
class DeviceControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Mock private ListDevicesUseCase listDevicesUseCase;
    @Mock private GetDeviceDetailUseCase getDeviceDetailUseCase;
    @Mock private ManageDeviceUseCase manageDeviceUseCase;
    @Mock private UpdateDevicePropertyUseCase updateDevicePropertyUseCase;
    @Mock private EdgeRestMapper mapper;

    @InjectMocks
    private DeviceController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    @DisplayName("GET /api/v1/edge/devices - 디바이스 목록을 200으로 반환한다")
    void listDevices_shouldReturn200() throws Exception {
        var device = TestFixtures.anEdgeDevice();
        var response = new DeviceResponse("temperature-sensor-01", "uid-01",
                "edge-devices", "temp-model", "edge-node-01", "ONLINE", Map.of());

        when(listDevicesUseCase.listDevices(1L, "edge-devices")).thenReturn(List.of(device));
        when(mapper.toDeviceResponse(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/edge/devices")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].name").value("temperature-sensor-01"));
    }

    @Test
    @DisplayName("GET /api/v1/edge/devices/{deviceName} - 디바이스 상세를 200으로 반환한다")
    void getDevice_shouldReturn200() throws Exception {
        var device = TestFixtures.anEdgeDevice();
        var propResponse = new DeviceDetailResponse.PropertyResponse(
                "temperature", "25.0", "24.8", Instant.now());
        var response = new DeviceDetailResponse("temperature-sensor-01", "uid-01",
                "edge-devices", "temp-model", "edge-node-01", "ONLINE",
                List.of(propResponse), Map.of());

        when(getDeviceDetailUseCase.getDeviceDetail(1L, "edge-devices", "temperature-sensor-01"))
                .thenReturn(device);
        when(mapper.toDeviceDetailResponse(any())).thenReturn(response);

        mockMvc.perform(get("/api/v1/edge/devices/temperature-sensor-01")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("temperature-sensor-01"));
    }

    @Test
    @DisplayName("POST /api/v1/edge/devices - 디바이스 생성 시 201을 반환한다")
    void createDevice_shouldReturn201() throws Exception {
        var request = new CreateDeviceRequest(1L, "edge-devices", "sensor-01",
                "temp-model", "edge-node-01", Map.of());
        var device = TestFixtures.anEdgeDevice();
        var response = new DeviceDetailResponse("sensor-01", "uid-01",
                "edge-devices", "temp-model", "edge-node-01", "UNKNOWN",
                Collections.emptyList(), Map.of());

        when(manageDeviceUseCase.create(any())).thenReturn(device);
        when(mapper.toDeviceDetailResponse(any())).thenReturn(response);

        mockMvc.perform(post("/api/v1/edge/devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("sensor-01"));
    }

    @Test
    @DisplayName("DELETE /api/v1/edge/devices/{deviceName} - 디바이스 삭제 시 204를 반환한다")
    void deleteDevice_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/edge/devices/sensor-01")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices"))
                .andExpect(status().isNoContent());

        verify(manageDeviceUseCase).delete(1L, "edge-devices", "sensor-01");
    }

    @Test
    @DisplayName("PUT /api/v1/edge/devices/{deviceName}/desired - 속성 변경 시 200을 반환한다")
    void updateDesiredProperties_shouldReturn200() throws Exception {
        var request = new UpdateDesiredPropertyRequest(Map.of("temperature", "26.0"));
        var device = TestFixtures.anEdgeDevice();
        var response = new DeviceDetailResponse("sensor-01", "uid-01",
                "edge-devices", "temp-model", "edge-node-01", "ONLINE",
                Collections.emptyList(), Map.of());

        when(updateDevicePropertyUseCase.updateDesiredProperties(any(), any(), any(), any()))
                .thenReturn(device);
        when(mapper.toDeviceDetailResponse(any())).thenReturn(response);

        mockMvc.perform(put("/api/v1/edge/devices/sensor-01/desired")
                        .param("clusterId", "1")
                        .param("namespace", "edge-devices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
