package com.kubemanager.common.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class IntegrationEventTest {

    @Test
    void shouldCreateIntegrationEvent() {
        Instant now = Instant.now();
        Map<String, Object> payload = Map.of("key", "value");

        IntegrationEvent event = new IntegrationEvent(
            "event-id-1",
            "TEST_EVENT",
            "km-test",
            now,
            payload
        );

        assertThat(event.eventId()).isEqualTo("event-id-1");
        assertThat(event.eventType()).isEqualTo("TEST_EVENT");
        assertThat(event.source()).isEqualTo("km-test");
        assertThat(event.timestamp()).isEqualTo(now);
        assertThat(event.payload()).isEqualTo(payload);
    }

    @Test
    void shouldSerializeToJson() throws Exception {
        ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        IntegrationEvent event = new IntegrationEvent(
            "event-id-2",
            "USER_REGISTERED",
            "km-auth",
            Instant.parse("2024-01-01T00:00:00Z"),
            Map.of("userId", "user-123")
        );

        String json = mapper.writeValueAsString(event);

        assertThat(json).contains("event-id-2");
        assertThat(json).contains("USER_REGISTERED");
        assertThat(json).contains("km-auth");
        assertThat(json).contains("user-123");
    }

    @Test
    void shouldSupportRecordEquality() {
        Instant now = Instant.now();
        Map<String, Object> payload = Map.of();

        IntegrationEvent event1 = new IntegrationEvent("id", "TYPE", "src", now, payload);
        IntegrationEvent event2 = new IntegrationEvent("id", "TYPE", "src", now, payload);

        assertThat(event1).isEqualTo(event2);
    }
}
