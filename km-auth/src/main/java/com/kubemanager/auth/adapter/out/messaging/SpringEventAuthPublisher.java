package com.kubemanager.auth.adapter.out.messaging;

import com.kubemanager.auth.application.port.out.AuthEventPort;
import com.kubemanager.common.core.event.DomainEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpringEventAuthPublisher implements AuthEventPort {

    private final ApplicationEventPublisher publisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, id={}", event.getEventType(), event.getEventId());
        publisher.publishEvent(event);
    }
}
