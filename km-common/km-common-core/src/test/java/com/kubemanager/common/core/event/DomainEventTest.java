package com.kubemanager.common.core.event;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@DisplayName("DomainEvent 단위 테스트")
class DomainEventTest {

    static class TestEvent extends DomainEvent {
        private final String payload;

        TestEvent(String payload) {
            super();
            this.payload = payload;
        }

        @Override
        public String getEventType() {
            return "TEST_EVENT";
        }

        public String getPayload() {
            return payload;
        }
    }

    @Test
    @DisplayName("도메인 이벤트 생성 시 eventId가 UUID 형식으로 자동 생성된다")
    void should_generate_uuid_event_id_when_created() {
        TestEvent event = new TestEvent("test-payload");

        String eventId = event.getEventId();

        assertThat(eventId).isNotNull();
        assertThat(eventId).hasSize(36);
        // Verify UUID format
        assertThatCode(() -> UUID.fromString(eventId)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("도메인 이벤트 생성 시 occurredAt이 현재 시간으로 설정된다")
    void should_set_occurred_at_to_now_when_created() {
        Instant before = Instant.now().minusMillis(10);

        TestEvent event = new TestEvent("test-payload");

        assertThat(event.getOccurredAt()).isAfterOrEqualTo(before);
        assertThat(event.getOccurredAt()).isBeforeOrEqualTo(Instant.now().plusMillis(10));
    }

    @Test
    @DisplayName("getEventType()이 구현 클래스에서 정의한 타입을 반환한다")
    void should_return_event_type_from_subclass() {
        TestEvent event = new TestEvent("payload");

        assertThat(event.getEventType()).isEqualTo("TEST_EVENT");
    }

    @Test
    @DisplayName("두 이벤트는 서로 다른 eventId를 가진다")
    void should_have_unique_event_ids_for_different_events() {
        TestEvent event1 = new TestEvent("payload1");
        TestEvent event2 = new TestEvent("payload2");

        assertThat(event1.getEventId()).isNotEqualTo(event2.getEventId());
    }

    @Test
    @DisplayName("이벤트 페이로드에 접근할 수 있다")
    void should_access_payload_when_retrieved() {
        TestEvent event = new TestEvent("my-payload");

        assertThat(event.getPayload()).isEqualTo("my-payload");
    }
}
