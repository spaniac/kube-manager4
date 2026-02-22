package com.kubemanager.auth.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.auth.adapter.in.rest.dto.CreateRoleRequest;
import com.kubemanager.auth.adapter.in.rest.dto.RoleResponse;
import com.kubemanager.auth.adapter.in.rest.dto.UpdateRoleRequest;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.ManageRoleUseCase;
import com.kubemanager.auth.domain.model.Permission;
import com.kubemanager.auth.domain.model.Role;
import com.kubemanager.auth.domain.model.RoleScope;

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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("RoleController MockMvc 테스트")
@ExtendWith(MockitoExtension.class)
class RoleControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private ManageRoleUseCase manageRoleUseCase;

    @Mock
    private AuthRestMapper mapper;

    @InjectMocks
    private RoleController roleController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(roleController).build();
    }

    private Role buildRole(Long id, String name) {
        return new Role(id, name, RoleScope.PLATFORM, name + " Display",
                "Description", List.of(new Permission("*", List.of("*"))),
                false, Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600));
    }

    private RoleResponse buildRoleResponse(Long id, String name) {
        return new RoleResponse(id, name, "PLATFORM", name + " Display",
                "Description", List.of(), false,
                Instant.now().minusSeconds(86400), Instant.now().minusSeconds(3600));
    }

    @Test
    @DisplayName("역할 목록 조회 시 200을 반환해야 한다")
    void should_return200_when_listRoles() throws Exception {
        var role = buildRole(1L, "PLATFORM_ADMIN");
        var roleResponse = buildRoleResponse(1L, "PLATFORM_ADMIN");

        when(manageRoleUseCase.listAll()).thenReturn(List.of(role));
        when(mapper.toRoleResponse(role)).thenReturn(roleResponse);

        mockMvc.perform(get("/api/v1/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].name").value("PLATFORM_ADMIN"));
    }

    @Test
    @DisplayName("유효한 요청으로 역할 생성 시 200을 반환해야 한다")
    void should_return200_when_createRoleWithValidRequest() throws Exception {
        var request = new CreateRoleRequest("NEW_ROLE", "PLATFORM",
                "New Role", "Description",
                List.of(new CreateRoleRequest.PermissionDto("resource", List.of("read"))));
        var role = buildRole(2L, "NEW_ROLE");
        var roleResponse = buildRoleResponse(2L, "NEW_ROLE");

        when(manageRoleUseCase.create(any())).thenReturn(role);
        when(mapper.toRoleResponse(role)).thenReturn(roleResponse);
        when(mapper.toPermissionDomain(any())).thenReturn(List.of());

        mockMvc.perform(post("/api/v1/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("NEW_ROLE"));
    }

    @Test
    @DisplayName("ID로 역할 조회 시 200을 반환해야 한다")
    void should_return200_when_getRoleById() throws Exception {
        var role = buildRole(1L, "PLATFORM_ADMIN");
        var roleResponse = buildRoleResponse(1L, "PLATFORM_ADMIN");

        when(manageRoleUseCase.getById(1L)).thenReturn(role);
        when(mapper.toRoleResponse(role)).thenReturn(roleResponse);

        mockMvc.perform(get("/api/v1/roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("PLATFORM_ADMIN"));
    }

    @Test
    @DisplayName("역할 수정 시 200을 반환해야 한다")
    void should_return200_when_updateRole() throws Exception {
        var request = new UpdateRoleRequest("Updated Display", "Updated desc", null);
        var role = buildRole(1L, "PLATFORM_ADMIN");
        var roleResponse = buildRoleResponse(1L, "PLATFORM_ADMIN");

        when(manageRoleUseCase.update(eq(1L), any())).thenReturn(role);
        when(mapper.toRoleResponse(role)).thenReturn(roleResponse);

        mockMvc.perform(put("/api/v1/roles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("역할 삭제 시 200을 반환해야 한다")
    void should_return200_when_deleteRole() throws Exception {
        doNothing().when(manageRoleUseCase).delete(1L);

        mockMvc.perform(delete("/api/v1/roles/1"))
                .andExpect(status().isOk());
    }
}
