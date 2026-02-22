package com.kubemanager.edge.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.edge.application.port.out.EdgeEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventEdgePublisher implements EdgeEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, id={}",
                event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }
}
