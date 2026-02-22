package com.kubemanager.logging.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.logging.application.port.out.LoggingEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventLoggingPublisher implements LoggingEventPort {

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event locally: {}", event.getEventType());
        eventPublisher.publishEvent(event);
    }
}
