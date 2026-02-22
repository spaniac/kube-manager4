package com.kubemanager.logging.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface LoggingEventPort {

    void publish(DomainEvent event);
}
