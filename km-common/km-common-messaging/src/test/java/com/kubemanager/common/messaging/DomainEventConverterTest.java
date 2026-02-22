package com.kubemanager.common.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventConverterTest {

    private DomainEventConverter converter;

    @BeforeEach
    void setUp() {
        converter = new DomainEventConverter();
    }

    @Test
    void shouldConvertDomainEventToIntegrationEvent() {
        DomainEvent domainEvent = new DomainEvent() {
            @Override
            public String getEventType() {
                return "USER_REGISTERED";
            }
        };

        IntegrationEvent result = converter.convert(domainEvent, "km-auth");

        assertThat(result.eventId()).isEqualTo(domainEvent.getEventId());
        assertThat(result.eventType()).isEqualTo("USER_REGISTERED");
        assertThat(result.source()).isEqualTo("km-auth");
        assertThat(result.timestamp()).isEqualTo(domainEvent.getOccurredAt());
    }

    @Test
    void shouldIncludeBasicFieldsInPayload() {
        DomainEvent domainEvent = new DomainEvent() {
            @Override
            public String getEventType() {
                return "CLUSTER_CREATED";
            }
        };

        IntegrationEvent result = converter.convert(domainEvent, "km-cluster");

        assertThat(result.payload()).containsKey("eventId");
        assertThat(result.payload()).containsKey("eventType");
        assertThat(result.payload()).containsKey("occurredAt");
        assertThat(result.payload().get("eventType")).isEqualTo("CLUSTER_CREATED");
    }

    @Test
    void shouldPreserveSource() {
        DomainEvent domainEvent = new DomainEvent() {
            @Override
            public String getEventType() {
                return "WORKSPACE_CREATED";
            }
        };

        IntegrationEvent authEvent = converter.convert(domainEvent, "km-auth");
        IntegrationEvent clusterEvent = converter.convert(domainEvent, "km-cluster");

        assertThat(authEvent.source()).isEqualTo("km-auth");
        assertThat(clusterEvent.source()).isEqualTo("km-cluster");
    }
}
