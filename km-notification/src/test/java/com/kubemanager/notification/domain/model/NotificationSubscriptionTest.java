package com.kubemanager.notification.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationSubscriptionTest {

    @Test
    void shouldCreateNotificationSubscription() {
        var subscription = new NotificationSubscription(
                1L,
                10L,
                "cluster.*",
                5L,
                true,
                Instant.now(),
                Instant.now()
        );

        assertThat(subscription.id()).isEqualTo(1L);
        assertThat(subscription.userId()).isEqualTo(10L);
        assertThat(subscription.eventPattern()).isEqualTo("cluster.*");
        assertThat(subscription.channelId()).isEqualTo(5L);
        assertThat(subscription.enabled()).isTrue();
    }

    @Test
    void shouldHandleNullId_forNewSubscription() {
        var subscription = new NotificationSubscription(
                null, 1L, "monitor.alert", 1L, true,
                Instant.now(), Instant.now()
        );

        assertThat(subscription.id()).isNull();
        assertThat(subscription.eventPattern()).isEqualTo("monitor.alert");
    }

    @Test
    void shouldStoreDisabledState() {
        var subscription = new NotificationSubscription(
                1L, 1L, "cluster.*", 1L, false,
                Instant.now(), Instant.now()
        );

        assertThat(subscription.enabled()).isFalse();
    }

    @Test
    void shouldPreserveTimestamps() {
        var now = Instant.now();
        var subscription = new NotificationSubscription(
                1L, 1L, "cluster.*", 1L, true, now, now
        );

        assertThat(subscription.createdAt()).isEqualTo(now);
        assertThat(subscription.updatedAt()).isEqualTo(now);
    }
}
