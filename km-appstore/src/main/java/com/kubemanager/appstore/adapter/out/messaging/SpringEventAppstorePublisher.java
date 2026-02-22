package com.kubemanager.appstore.adapter.out.messaging;

import com.kubemanager.appstore.application.port.out.AppstoreEventPort;
import com.kubemanager.common.core.event.DomainEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventAppstorePublisher implements AppstoreEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, id={}",
                event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }
}
