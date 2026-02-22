package com.kubemanager.notification.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.advice.GlobalExceptionHandler;
import com.kubemanager.notification.adapter.in.rest.dto.ChannelResponse;
import com.kubemanager.notification.adapter.in.rest.dto.CreateChannelRequest;
import com.kubemanager.notification.adapter.in.rest.dto.UpdateChannelRequest;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.ManageChannelUseCase;
import com.kubemanager.notification.application.port.in.TestChannelUseCase;
import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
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
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationChannelControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManageChannelUseCase manageChannelUseCase;
    @Mock private TestChannelUseCase testChannelUseCase;
    @Mock private NotificationRestMapper mapper;

    @InjectMocks
    private NotificationChannelController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listChannels_shouldReturn200() throws Exception {
        var channels = List.of(TestFixtures.aChannel(1L, "ch1"));
        var pageResponse = new PageResponse<>(channels, 0, 20, 1L, 1, false, false);
        var channelResponse = new ChannelResponse(1L, "ch1", ChannelType.SLACK, true, false, 1L,
                Instant.now(), Instant.now());

        when(manageChannelUseCase.list(any())).thenReturn(pageResponse);
        when(mapper.toResponse(any(com.kubemanager.notification.domain.model.NotificationChannel.class)))
                .thenReturn(channelResponse);

        mockMvc.perform(get("/api/v1/notifications/channels")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());
    }

    @Test
    void createChannel_shouldReturn201() throws Exception {
        var request = new CreateChannelRequest("new-ch", ChannelType.SLACK,
                Map.of("webhookUrl", "https://hooks.slack.com/test"));
        var channel = TestFixtures.aChannel(1L, "new-ch");
        var response = new ChannelResponse(1L, "new-ch", ChannelType.SLACK, true, false, 1L,
                Instant.now(), Instant.now());

        when(manageChannelUseCase.create(any())).thenReturn(channel);
        when(mapper.toResponse(channel)).thenReturn(response);

        mockMvc.perform(post("/api/v1/notifications/channels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void getChannel_shouldReturn200_whenExists() throws Exception {
        var channel = TestFixtures.aChannel(1L, "ch");
        var response = new ChannelResponse(1L, "ch", ChannelType.SLACK, true, false, 1L,
                Instant.now(), Instant.now());

        when(manageChannelUseCase.getById(1L)).thenReturn(channel);
        when(mapper.toResponse(channel)).thenReturn(response);

        mockMvc.perform(get("/api/v1/notifications/channels/1"))
                .andExpect(status().isOk());
    }

    @Test
    void updateChannel_shouldReturn200() throws Exception {
        var request = new UpdateChannelRequest("updated-ch", Map.of("key", "val"), true);
        var channel = TestFixtures.aChannel(1L, "updated-ch");
        var response = new ChannelResponse(1L, "updated-ch", ChannelType.SLACK, true, false, 1L,
                Instant.now(), Instant.now());

        when(manageChannelUseCase.update(any())).thenReturn(channel);
        when(mapper.toResponse(channel)).thenReturn(response);

        mockMvc.perform(put("/api/v1/notifications/channels/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteChannel_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/notifications/channels/1"))
                .andExpect(status().isNoContent());

        verify(manageChannelUseCase).delete(1L);
    }

    @Test
    void testChannel_shouldReturn200() throws Exception {
        mockMvc.perform(post("/api/v1/notifications/channels/1/test"))
                .andExpect(status().isOk());

        verify(testChannelUseCase).testChannel(1L);
    }
}
