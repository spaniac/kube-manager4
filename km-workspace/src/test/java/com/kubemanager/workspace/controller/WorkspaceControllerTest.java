package com.kubemanager.workspace.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.workspace.adapter.in.rest.WorkspaceController;
import com.kubemanager.workspace.adapter.in.rest.dto.CreateWorkspaceRequest;
import com.kubemanager.workspace.adapter.in.rest.mapper.WorkspaceRestMapper;
import com.kubemanager.workspace.application.port.in.BindNamespaceUseCase;
import com.kubemanager.workspace.application.port.in.CreateWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.DeleteWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.GetWorkspaceUseCase;
import com.kubemanager.workspace.application.port.in.ListWorkspacesUseCase;
import com.kubemanager.workspace.application.port.in.ManageMemberUseCase;
import com.kubemanager.workspace.application.port.in.ManageQuotaUseCase;
import com.kubemanager.workspace.application.port.in.UpdateWorkspaceUseCase;
import com.kubemanager.workspace.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class WorkspaceControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private CreateWorkspaceUseCase createWorkspaceUseCase;
    @Mock private GetWorkspaceUseCase getWorkspaceUseCase;
    @Mock private ListWorkspacesUseCase listWorkspacesUseCase;
    @Mock private UpdateWorkspaceUseCase updateWorkspaceUseCase;
    @Mock private DeleteWorkspaceUseCase deleteWorkspaceUseCase;
    @Mock private ManageMemberUseCase manageMemberUseCase;
    @Mock private BindNamespaceUseCase bindNamespaceUseCase;
    @Mock private ManageQuotaUseCase manageQuotaUseCase;
    @Mock private WorkspaceRestMapper mapper;

    @InjectMocks
    private WorkspaceController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getWorkspace_shouldReturn200_whenExists() throws Exception {
        var workspace = TestFixtures.aWorkspace(1L, "test-ws");
        when(getWorkspaceUseCase.getById(1L)).thenReturn(workspace);
        when(mapper.toResponse(workspace)).thenReturn(null);

        mockMvc.perform(get("/api/v1/workspaces/1"))
                .andExpect(status().isOk());
    }

    @Test
    void createWorkspace_shouldReturn201_withValidRequest() throws Exception {
        var request = new CreateWorkspaceRequest("new-ws", "New WS", "desc", 1L);
        var workspace = TestFixtures.aWorkspace(1L, "new-ws");

        when(createWorkspaceUseCase.create(any())).thenReturn(workspace);
        when(mapper.toResponse(workspace)).thenReturn(null);

        mockMvc.perform(post("/api/v1/workspaces")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void listWorkspaces_shouldReturn200() throws Exception {
        var workspaces = List.of(TestFixtures.aWorkspace(1L, "ws1"));
        var pageResponse = new PageResponse<>(workspaces, 0, 20, 1L, 1, false, false);

        when(listWorkspacesUseCase.list(any(), any())).thenReturn(pageResponse);

        mockMvc.perform(get("/api/v1/workspaces").param("page", "1").param("size", "20"))
                .andExpect(status().isOk());
    }
}
