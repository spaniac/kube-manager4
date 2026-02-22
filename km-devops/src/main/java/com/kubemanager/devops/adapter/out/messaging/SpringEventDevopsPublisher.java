package com.kubemanager.devops.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.devops.application.port.out.DevopsEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventDevopsPublisher implements DevopsEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, id={}",
                event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }
}
