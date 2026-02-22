package com.kubemanager.resource.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("SpringEventResourcePublisher 단위 테스트")
@ExtendWith(MockitoExtension.class)
class SpringEventResourcePublisherTest {

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks
    private SpringEventResourcePublisher publisher;

    @Test
    @DisplayName("도메인 이벤트를 ApplicationEventPublisher로 발행해야 한다")
    void should_publishEvent_when_publish() {
        DomainEvent event = mock(DomainEvent.class);

        publisher.publish(event);

        verify(applicationEventPublisher).publishEvent(event);
    }

    @Test
    @DisplayName("여러 이벤트를 각각 발행해야 한다")
    void should_publishEachEvent_when_multipleEvents() {
        DomainEvent event1 = mock(DomainEvent.class);
        DomainEvent event2 = mock(DomainEvent.class);

        publisher.publish(event1);
        publisher.publish(event2);

        verify(applicationEventPublisher).publishEvent(event1);
        verify(applicationEventPublisher).publishEvent(event2);
    }
}
