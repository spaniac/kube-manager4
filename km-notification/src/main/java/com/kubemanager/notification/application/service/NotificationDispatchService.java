package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.messaging.IntegrationEvent;
import com.kubemanager.notification.application.port.in.GetNotificationHistoryUseCase;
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
import com.kubemanager.notification.domain.model.InAppNotification;
import com.kubemanager.notification.domain.model.NotificationChannel;
import com.kubemanager.notification.domain.model.NotificationHistory;
import com.kubemanager.notification.domain.model.NotificationStatus;
import com.kubemanager.notification.domain.model.NotificationSubscription;
import com.kubemanager.notification.domain.model.NotificationTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationDispatchService implements GetNotificationHistoryUseCase {

    private final SubscriptionPersistencePort subscriptionPersistencePort;
    private final ChannelPersistencePort channelPersistencePort;
    private final HistoryPersistencePort historyPersistencePort;
    private final InAppNotificationPersistencePort inAppNotificationPersistencePort;
    private final InAppNotificationPort inAppNotificationPort;
    private final TemplatePersistencePort templatePersistencePort;
    private final EmailSenderPort emailSenderPort;
    private final SlackSenderPort slackSenderPort;
    private final WebhookSenderPort webhookSenderPort;
    private final TelegramSenderPort telegramSenderPort;

    @Transactional
    public void dispatch(IntegrationEvent event) {
        log.debug("Dispatching notification for event: type={}, source={}", event.eventType(), event.source());

        List<NotificationSubscription> subscriptions =
                subscriptionPersistencePort.findEnabledByEventPattern(event.eventType());

        if (subscriptions.isEmpty()) {
            log.debug("No subscriptions found for event type: {}", event.eventType());
            return;
        }

        String title = extractTitle(event);
        String message = extractMessage(event);
        String severity = extractSeverity(event);

        for (NotificationSubscription subscription : subscriptions) {
            channelPersistencePort.findById(subscription.channelId())
                    .filter(NotificationChannel::enabled)
                    .ifPresent(channel -> {
                        String resolvedTitle = title;
                        String resolvedMessage = message;

                        var template = templatePersistencePort
                                .findByEventTypeAndChannelType(event.eventType(), channel.type());
                        if (template.isPresent()) {
                            resolvedTitle = renderTemplate(template.get().titleTemplate(), event.payload());
                            resolvedMessage = renderTemplate(template.get().bodyTemplate(), event.payload());
                        }

                        sendToChannel(channel, resolvedTitle, resolvedMessage, event, severity);
                    });

            // Create in-app notification for the subscriber
            var inAppNotification = new InAppNotification(
                    null,
                    subscription.userId(),
                    title,
                    message,
                    severity != null ? severity : "INFO",
                    event.eventType(),
                    extractLink(event),
                    false,
                    Instant.now()
            );
            InAppNotification saved = inAppNotificationPersistencePort.save(inAppNotification);
            inAppNotificationPort.pushToUser(subscription.userId(), saved);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationHistory> search(Pageable pageable, String eventType, String status) {
        var page = historyPersistencePort.search(pageable, eventType, status);
        return PageResponse.from(page);
    }

    private void sendToChannel(NotificationChannel channel, String title, String message,
                               IntegrationEvent event, String severity) {
        NotificationStatus status;
        String errorMessage = null;

        try {
            switch (channel.type()) {
                case EMAIL -> emailSenderPort.sendEmail(channel.config(), title, message);
                case SLACK -> slackSenderPort.sendSlackMessage(channel.config(), title, message);
                case WEBHOOK -> webhookSenderPort.sendWebhook(channel.config(), title, message, event.payload());
                case TELEGRAM -> telegramSenderPort.sendTelegramMessage(channel.config(), title, message);
            }
            status = NotificationStatus.SENT;
            log.info("Notification sent: channel={}, event={}", channel.name(), event.eventType());
        } catch (Exception e) {
            status = NotificationStatus.FAILED;
            errorMessage = e.getMessage();
            log.error("Notification send failed: channel={}, event={}, error={}",
                    channel.name(), event.eventType(), e.getMessage());
        }

        var history = new NotificationHistory(
                null,
                channel.id(),
                channel.name(),
                channel.type(),
                event.eventType(),
                event.source(),
                severity,
                title,
                message,
                event.payload(),
                status,
                errorMessage,
                0,
                status == NotificationStatus.SENT ? Instant.now() : null,
                Instant.now()
        );
        historyPersistencePort.save(history);
    }

    private String renderTemplate(String template, Map<String, Object> payload) {
        if (template == null || payload == null) return template;
        String result = template;
        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            result = result.replace("{{." + entry.getKey() + "}}",
                    entry.getValue() != null ? entry.getValue().toString() : "");
        }
        return result;
    }

    private String extractTitle(IntegrationEvent event) {
        Object title = event.payload() != null ? event.payload().get("title") : null;
        return title != null ? title.toString() : event.eventType();
    }

    private String extractMessage(IntegrationEvent event) {
        Object message = event.payload() != null ? event.payload().get("message") : null;
        return message != null ? message.toString() : "Event: " + event.eventType();
    }

    private String extractSeverity(IntegrationEvent event) {
        Object severity = event.payload() != null ? event.payload().get("severity") : null;
        return severity != null ? severity.toString() : null;
    }

    private String extractLink(IntegrationEvent event) {
        Object link = event.payload() != null ? event.payload().get("link") : null;
        return link != null ? link.toString() : null;
    }
}
