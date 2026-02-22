package com.kubemanager.monitor.adapter.out.messaging;

import com.kubemanager.common.core.event.DomainEvent;
import com.kubemanager.monitor.application.port.out.MonitorEventPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class SpringEventMonitorPublisher implements MonitorEventPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: type={}, id={}",
                event.getEventType(), event.getEventId());
        applicationEventPublisher.publishEvent(event);
    }
}
