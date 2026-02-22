package com.kubemanager.auth.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.auth.adapter.in.rest.dto.CreateUserRequest;
import com.kubemanager.auth.adapter.in.rest.dto.UpdateUserRequest;
import com.kubemanager.auth.adapter.in.rest.dto.UserResponse;
import com.kubemanager.auth.adapter.in.rest.mapper.AuthRestMapper;
import com.kubemanager.auth.application.port.in.ChangePasswordUseCase;
import com.kubemanager.auth.application.port.in.CreateUserUseCase;
import com.kubemanager.auth.application.port.in.GetUserPermissionsUseCase;
import com.kubemanager.auth.application.port.in.GetUserUseCase;
import com.kubemanager.auth.application.port.in.ListUsersUseCase;
import com.kubemanager.auth.application.port.in.UpdateUserUseCase;
import com.kubemanager.auth.domain.model.User;
import com.kubemanager.auth.domain.model.UserStatus;
import com.kubemanager.common.core.dto.PageResponse;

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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UserController MockMvc 테스트")
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    private CreateUserUseCase createUserUseCase;

    @Mock
    private GetUserUseCase getUserUseCase;

    @Mock
    private ListUsersUseCase listUsersUseCase;

    @Mock
    private UpdateUserUseCase updateUserUseCase;

    @Mock
    private ChangePasswordUseCase changePasswordUseCase;

    @Mock
    private GetUserPermissionsUseCase getUserPermissionsUseCase;

    @Mock
    private AuthRestMapper mapper;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    private UserResponse buildUserResponse(Long id, String username) {
        return new UserResponse(id, username, username + "@example.com",
                "Display " + username, null, "ACTIVE",
                Instant.now().minusSeconds(3600), Instant.now().minusSeconds(86400),
                Instant.now().minusSeconds(3600));
    }

    private User buildUser(Long id, String username) {
        return new User(id, username, username + "@example.com",
                "hash", "Display " + username, null,
                UserStatus.ACTIVE, null, null,
                0, null, Instant.now().minusSeconds(86400),
                Instant.now().minusSeconds(3600), null);
    }

    @Test
    @DisplayName("사용자 목록 조회 시 200을 반환해야 한다")
    void should_return200_when_listUsers() throws Exception {
        var userResponse = buildUserResponse(1L, "testuser");
        when(listUsersUseCase.list(any(), any())).thenReturn(
                new PageResponse<>(List.of(buildUser(1L, "testuser")), 1, 20, 1L, 1, false, false)
        );
        when(mapper.toUserResponse(any())).thenReturn(userResponse);

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("유효한 요청으로 사용자 생성 시 200을 반환해야 한다")
    void should_return200_when_createUserWithValidRequest() throws Exception {
        var request = new CreateUserRequest("newuser", "new@example.com",
                "password123", "New User", null);
        var user = buildUser(10L, "newuser");
        var userResponse = buildUserResponse(10L, "newuser");

        when(createUserUseCase.create(any())).thenReturn(user);
        when(mapper.toUserResponse(user)).thenReturn(userResponse);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("newuser"));
    }

    @Test
    @DisplayName("ID로 사용자 조회 시 200을 반환해야 한다")
    void should_return200_when_getUserById() throws Exception {
        var user = buildUser(1L, "testuser");
        var userResponse = buildUserResponse(1L, "testuser");

        when(getUserUseCase.getById(1L)).thenReturn(user);
        when(mapper.toUserResponse(user)).thenReturn(userResponse);

        mockMvc.perform(get("/api/v1/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("사용자 정보 수정 시 200을 반환해야 한다")
    void should_return200_when_updateUser() throws Exception {
        var request = new UpdateUserRequest("updated@example.com", "Updated Name", null, null);
        var user = buildUser(1L, "testuser");
        var userResponse = buildUserResponse(1L, "testuser");

        when(updateUserUseCase.update(eq(1L), any())).thenReturn(user);
        when(mapper.toUserResponse(user)).thenReturn(userResponse);

        mockMvc.perform(put("/api/v1/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("사용자 권한 목록 조회 시 200을 반환해야 한다")
    void should_return200_when_getUserPermissions() throws Exception {
        when(getUserPermissionsUseCase.getPermissions(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/users/1/permissions"))
                .andExpect(status().isOk());
    }
}
