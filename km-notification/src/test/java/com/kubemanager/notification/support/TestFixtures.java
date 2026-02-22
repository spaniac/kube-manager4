package com.kubemanager.notification.support;

import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.InAppNotification;
import com.kubemanager.notification.domain.model.NotificationChannel;
import com.kubemanager.notification.domain.model.NotificationHistory;
import com.kubemanager.notification.domain.model.NotificationStatus;
import com.kubemanager.notification.domain.model.NotificationSubscription;

import java.time.Instant;
import java.util.Map;

public class TestFixtures {

    public static NotificationChannel aChannel() {
        return new NotificationChannel(
                1L,
                "test-channel",
                ChannelType.SLACK,
                Map.of("webhookUrl", "https://hooks.slack.com/test"),
                true,
                false,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static NotificationChannel aChannel(Long id, String name) {
        return new NotificationChannel(
                id,
                name,
                ChannelType.SLACK,
                Map.of("webhookUrl", "https://hooks.slack.com/test"),
                true,
                false,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static NotificationChannel aChannel(Long id, String name, ChannelType type) {
        return new NotificationChannel(
                id,
                name,
                type,
                Map.of("webhookUrl", "https://hooks.slack.com/test"),
                true,
                false,
                1L,
                Instant.now(),
                Instant.now()
        );
    }

    public static NotificationSubscription aSubscription() {
        return new NotificationSubscription(
                1L,
                1L,
                "cluster.*",
                1L,
                true,
                Instant.now(),
                Instant.now()
        );
    }

    public static NotificationSubscription aSubscription(Long id, Long userId, Long channelId) {
        return new NotificationSubscription(
                id,
                userId,
                "cluster.*",
                channelId,
                true,
                Instant.now(),
                Instant.now()
        );
    }

    public static InAppNotification anInAppNotification() {
        return new InAppNotification(
                1L,
                1L,
                "Test Alert",
                "Test message body",
                "WARNING",
                "cluster.alert",
                "/clusters/1",
                false,
                Instant.now()
        );
    }

    public static InAppNotification anInAppNotification(Long id, Long userId, boolean read) {
        return new InAppNotification(
                id,
                userId,
                "Test Alert",
                "Test message body",
                "WARNING",
                "cluster.alert",
                "/clusters/1",
                read,
                Instant.now()
        );
    }

    public static NotificationHistory aHistory() {
        return new NotificationHistory(
                1L,
                1L,
                "test-channel",
                ChannelType.SLACK,
                "cluster.alert",
                "km-monitor",
                "WARNING",
                "Alert Title",
                "Alert Message",
                Map.of("clusterId", 1),
                NotificationStatus.SENT,
                null,
                0,
                Instant.now(),
                Instant.now()
        );
    }
}
