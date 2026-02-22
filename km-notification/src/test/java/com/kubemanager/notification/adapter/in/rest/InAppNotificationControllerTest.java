package com.kubemanager.notification.adapter.in.rest;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.advice.GlobalExceptionHandler;
import com.kubemanager.notification.adapter.in.rest.dto.InAppNotificationResponse;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.GetUserNotificationsUseCase;
import com.kubemanager.notification.application.port.in.MarkAsReadUseCase;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class InAppNotificationControllerTest {

    private MockMvc mockMvc;

    @Mock private GetUserNotificationsUseCase getUserNotificationsUseCase;
    @Mock private MarkAsReadUseCase markAsReadUseCase;
    @Mock private NotificationRestMapper mapper;

    @InjectMocks
    private InAppNotificationController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getMyNotifications_shouldReturn200() throws Exception {
        var notifications = List.of(TestFixtures.anInAppNotification());
        var pageResponse = new PageResponse<>(notifications, 0, 20, 1L, 1, false, false);
        var response = new InAppNotificationResponse(1L, 1L, "Alert", "msg", "WARNING",
                "cluster.alert", "/clusters/1", false, Instant.now());

        when(getUserNotificationsUseCase.getUserNotifications(any(), any())).thenReturn(pageResponse);
        when(mapper.toResponse(any(com.kubemanager.notification.domain.model.InAppNotification.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/v1/notifications/me")
                        .param("page", "1")
                        .param("size", "20"))
                .andExpect(status().isOk());
    }

    @Test
    void markAsRead_shouldReturn200() throws Exception {
        mockMvc.perform(put("/api/v1/notifications/me/1/read"))
                .andExpect(status().isOk());

        verify(markAsReadUseCase).markAsRead(eq(1L), any());
    }

    @Test
    void markAllAsRead_shouldReturn200() throws Exception {
        mockMvc.perform(put("/api/v1/notifications/me/read-all"))
                .andExpect(status().isOk());

        verify(markAsReadUseCase).markAllAsRead(any());
    }

    @Test
    void getUnreadCount_shouldReturn200() throws Exception {
        when(getUserNotificationsUseCase.getUnreadCount(any())).thenReturn(5L);

        mockMvc.perform(get("/api/v1/notifications/me/unread-count"))
                .andExpect(status().isOk());
    }
}
