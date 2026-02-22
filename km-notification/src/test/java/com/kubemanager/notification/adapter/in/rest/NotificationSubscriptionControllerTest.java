package com.kubemanager.notification.adapter.in.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.advice.GlobalExceptionHandler;
import com.kubemanager.notification.adapter.in.rest.dto.CreateSubscriptionRequest;
import com.kubemanager.notification.adapter.in.rest.dto.NotificationHistoryResponse;
import com.kubemanager.notification.adapter.in.rest.dto.SubscriptionResponse;
import com.kubemanager.notification.adapter.in.rest.dto.UpdateSubscriptionRequest;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.GetNotificationHistoryUseCase;
import com.kubemanager.notification.application.port.in.ManageSubscriptionUseCase;
import com.kubemanager.notification.domain.model.NotificationHistory;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class NotificationSubscriptionControllerTest {

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Mock private ManageSubscriptionUseCase manageSubscriptionUseCase;
    @Mock private GetNotificationHistoryUseCase getNotificationHistoryUseCase;
    @Mock private NotificationRestMapper mapper;

    @InjectMocks
    private NotificationSubscriptionController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listSubscriptions_shouldReturn200() throws Exception {
        var subscriptions = List.of(TestFixtures.aSubscription());
        var response = new SubscriptionResponse(1L, 1L, "cluster.*", 1L, true,
                Instant.now(), Instant.now());

        when(manageSubscriptionUseCase.listByUser(any())).thenReturn(subscriptions);
        when(mapper.toResponse(any(com.kubemanager.notification.domain.model.NotificationSubscription.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/notifications/subscriptions"))
                .andExpect(status().isOk());
    }

    @Test
    void createSubscription_shouldReturn201() throws Exception {
        var request = new CreateSubscriptionRequest("cluster.*", 1L);
        var subscription = TestFixtures.aSubscription();
        var response = new SubscriptionResponse(1L, 1L, "cluster.*", 1L, true,
                Instant.now(), Instant.now());

        when(manageSubscriptionUseCase.create(any())).thenReturn(subscription);
        when(mapper.toResponse(subscription)).thenReturn(response);

        mockMvc.perform(post("/api/v1/notifications/subscriptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void updateSubscription_shouldReturn200() throws Exception {
        var request = new UpdateSubscriptionRequest("monitor.*", false);
        var subscription = TestFixtures.aSubscription();
        var response = new SubscriptionResponse(1L, 1L, "monitor.*", 1L, false,
                Instant.now(), Instant.now());

        when(manageSubscriptionUseCase.update(any())).thenReturn(subscription);
        when(mapper.toResponse(subscription)).thenReturn(response);

        mockMvc.perform(put("/api/v1/notifications/subscriptions/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void deleteSubscription_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/v1/notifications/subscriptions/1"))
                .andExpect(status().isNoContent());

        verify(manageSubscriptionUseCase).delete(1L);
    }

    @Test
    void getHistory_shouldReturn200() throws Exception {
        var histories = List.of(TestFixtures.aHistory());
        var pageResponse = new PageResponse<>(histories, 0, 20, 1L, 1, false, false);
        var historyResponse = new NotificationHistoryResponse(
                1L, 1L, "ch", com.kubemanager.notification.domain.model.ChannelType.SLACK,
                "cluster.alert", "km-monitor", "WARNING", "Title", "Message",
                com.kubemanager.notification.domain.model.NotificationStatus.SENT,
                null, 0, Instant.now(), Instant.now());

        when(getNotificationHistoryUseCase.search(any(), any(), any())).thenReturn(pageResponse);
        when(mapper.toResponse(any(NotificationHistory.class))).thenReturn(historyResponse);

        mockMvc.perform(get("/api/v1/notifications/history")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());
    }
}
