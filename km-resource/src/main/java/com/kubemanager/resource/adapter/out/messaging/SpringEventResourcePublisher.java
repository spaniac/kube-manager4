package com.kubemanager.resource.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.resource.application.port.out.ResourceEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventResourcePublisher implements ResourceEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: {} ({})", event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }
}
