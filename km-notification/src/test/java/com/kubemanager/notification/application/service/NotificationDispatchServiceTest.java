package com.kubemanager.notification.application.service;

import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.application.port.out.EmailSenderPort;
import com.kubemanager.notification.application.port.out.HistoryPersistencePort;
import com.kubemanager.notification.application.port.out.InAppNotificationPersistencePort;
import com.kubemanager.notification.application.port.out.InAppNotificationPort;
import com.kubemanager.notification.application.port.out.SlackSenderPort;
import com.kubemanager.notification.application.port.out.SubscriptionPersistencePort;
import com.kubemanager.notification.application.port.out.TelegramSenderPort;
import com.kubemanager.notification.application.port.out.TemplatePersistencePort;
import com.kubemanager.notification.application.port.out.WebhookSenderPort;
import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.NotificationHistory;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationDispatchServiceTest {

    @Mock
    private SubscriptionPersistencePort subscriptionPersistencePort;

    @Mock
    private ChannelPersistencePort channelPersistencePort;

    @Mock
    private HistoryPersistencePort historyPersistencePort;

    @Mock
    private InAppNotificationPersistencePort inAppNotificationPersistencePort;

    @Mock
    private InAppNotificationPort inAppNotificationPort;

    @Mock
    private TemplatePersistencePort templatePersistencePort;

    @Mock
    private EmailSenderPort emailSenderPort;

    @Mock
    private SlackSenderPort slackSenderPort;

    @Mock
    private WebhookSenderPort webhookSenderPort;

    @Mock
    private TelegramSenderPort telegramSenderPort;

    @InjectMocks
    private NotificationDispatchService dispatchService;

    @Test
    void dispatch_shouldDoNothing_whenNoSubscriptionsFound() {
        var event = new IntegrationEvent("evt-1", "unknown.event", "test",
                Instant.now(), Map.of());

        when(subscriptionPersistencePort.findEnabledByEventPattern("unknown.event"))
                .thenReturn(List.of());

        dispatchService.dispatch(event);

        verify(slackSenderPort, never()).sendSlackMessage(anyMap(), anyString(), anyString());
        verify(historyPersistencePort, never()).save(any());
    }

    @Test
    void dispatch_shouldSendToChannel_whenSubscriptionExists() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of("title", "Alert!", "message", "CPU high"));
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        var inAppNotification = TestFixtures.anInAppNotification();

        when(subscriptionPersistencePort.findEnabledByEventPattern("cluster.alert"))
                .thenReturn(List.of(subscription));
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(templatePersistencePort.findByEventTypeAndChannelType("cluster.alert", ChannelType.SLACK))
                .thenReturn(Optional.empty());
        when(inAppNotificationPersistencePort.save(any())).thenReturn(inAppNotification);

        dispatchService.dispatch(event);

        verify(slackSenderPort).sendSlackMessage(anyMap(), eq("Alert!"), eq("CPU high"));
        verify(historyPersistencePort).save(any());
        verify(inAppNotificationPersistencePort).save(any());
        verify(inAppNotificationPort).pushToUser(eq(1L), any());
    }

    @Test
    void dispatch_shouldSkipDisabledChannel() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of("title", "Alert!"));
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        var disabledChannel = new com.kubemanager.notification.domain.model.NotificationChannel(
                1L, "disabled-ch", ChannelType.SLACK, Map.of(), false, false, 1L,
                Instant.now(), Instant.now());
        var inAppNotification = TestFixtures.anInAppNotification();

        when(subscriptionPersistencePort.findEnabledByEventPattern("cluster.alert"))
                .thenReturn(List.of(subscription));
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(disabledChannel));
        when(inAppNotificationPersistencePort.save(any())).thenReturn(inAppNotification);

        dispatchService.dispatch(event);

        verify(slackSenderPort, never()).sendSlackMessage(anyMap(), anyString(), anyString());
        // History should NOT be saved for disabled channel (sendToChannel is skipped)
        verify(historyPersistencePort, never()).save(any());
    }

    @Test
    void dispatch_shouldRecordFailedStatus_whenSendThrows() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of("title", "Alert!", "message", "CPU high"));
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        var inAppNotification = TestFixtures.anInAppNotification();

        when(subscriptionPersistencePort.findEnabledByEventPattern("cluster.alert"))
                .thenReturn(List.of(subscription));
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(templatePersistencePort.findByEventTypeAndChannelType("cluster.alert", ChannelType.SLACK))
                .thenReturn(Optional.empty());
        doThrow(new RuntimeException("Slack API error"))
                .when(slackSenderPort).sendSlackMessage(anyMap(), anyString(), anyString());
        when(inAppNotificationPersistencePort.save(any())).thenReturn(inAppNotification);

        dispatchService.dispatch(event);

        ArgumentCaptor<NotificationHistory> captor = ArgumentCaptor.forClass(NotificationHistory.class);
        verify(historyPersistencePort).save(captor.capture());
        assertThat(captor.getValue().status())
                .isEqualTo(com.kubemanager.notification.domain.model.NotificationStatus.FAILED);
        assertThat(captor.getValue().errorMessage()).isEqualTo("Slack API error");
    }

    @Test
    void dispatch_shouldExtractTitleFromPayload() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of("title", "Custom Title", "message", "Custom Message"));
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        var inAppNotification = TestFixtures.anInAppNotification();

        when(subscriptionPersistencePort.findEnabledByEventPattern("cluster.alert"))
                .thenReturn(List.of(subscription));
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(templatePersistencePort.findByEventTypeAndChannelType(anyString(), any()))
                .thenReturn(Optional.empty());
        when(inAppNotificationPersistencePort.save(any())).thenReturn(inAppNotification);

        dispatchService.dispatch(event);

        verify(slackSenderPort).sendSlackMessage(anyMap(), eq("Custom Title"), eq("Custom Message"));
    }

    @Test
    void dispatch_shouldFallbackToEventType_whenNoTitleInPayload() {
        var event = new IntegrationEvent("evt-1", "cluster.alert", "km-monitor",
                Instant.now(), Map.of());
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        var inAppNotification = TestFixtures.anInAppNotification();

        when(subscriptionPersistencePort.findEnabledByEventPattern("cluster.alert"))
                .thenReturn(List.of(subscription));
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(templatePersistencePort.findByEventTypeAndChannelType(anyString(), any()))
                .thenReturn(Optional.empty());
        when(inAppNotificationPersistencePort.save(any())).thenReturn(inAppNotification);

        dispatchService.dispatch(event);

        verify(slackSenderPort).sendSlackMessage(anyMap(), eq("cluster.alert"), eq("Event: cluster.alert"));
    }

    @Test
    void search_shouldDelegateToHistoryPersistencePort() {
        var histories = List.of(TestFixtures.aHistory());
        Page<NotificationHistory> page = new PageImpl<>(histories, PageRequest.of(0, 20), 1);
        when(historyPersistencePort.search(any(), eq("cluster.alert"), eq("SENT"))).thenReturn(page);

        var result = dispatchService.search(PageRequest.of(0, 20), "cluster.alert", "SENT");

        assertThat(result.items()).hasSize(1);
    }
}
