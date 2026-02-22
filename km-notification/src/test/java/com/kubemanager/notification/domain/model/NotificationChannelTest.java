package com.kubemanager.notification.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class NotificationChannelTest {

    @Test
    void shouldCreateNotificationChannel() {
        var channel = new NotificationChannel(
                1L,
                "slack-alerts",
                ChannelType.SLACK,
                Map.of("webhookUrl", "https://hooks.slack.com/test"),
                true,
                false,
                1L,
                Instant.now(),
                Instant.now()
        );

        assertThat(channel.id()).isEqualTo(1L);
        assertThat(channel.name()).isEqualTo("slack-alerts");
        assertThat(channel.type()).isEqualTo(ChannelType.SLACK);
        assertThat(channel.config()).containsKey("webhookUrl");
        assertThat(channel.enabled()).isTrue();
        assertThat(channel.verified()).isFalse();
        assertThat(channel.createdBy()).isEqualTo(1L);
    }

    @Test
    void shouldSupportAllChannelTypes() {
        for (ChannelType type : ChannelType.values()) {
            var channel = new NotificationChannel(
                    null, "channel-" + type.name(), type,
                    Map.of(), true, false, 1L,
                    Instant.now(), Instant.now()
            );
            assertThat(channel.type()).isEqualTo(type);
        }
    }

    @Test
    void shouldHandleNullId_forNewChannel() {
        var channel = new NotificationChannel(
                null, "new-channel", ChannelType.EMAIL,
                Map.of("to", "test@example.com"),
                true, false, 1L,
                Instant.now(), Instant.now()
        );

        assertThat(channel.id()).isNull();
        assertThat(channel.name()).isEqualTo("new-channel");
    }

    @Test
    void shouldStoreConfigMap() {
        var config = Map.of(
                "webhookUrl", "https://hooks.slack.com/test",
                "channel", "#alerts"
        );
        var channel = new NotificationChannel(
                1L, "slack", ChannelType.SLACK, config,
                true, true, 1L,
                Instant.now(), Instant.now()
        );

        assertThat(channel.config()).hasSize(2);
        assertThat(channel.config().get("channel")).isEqualTo("#alerts");
    }
}
