package com.kubemanager.resource.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface ResourceEventPort {

    void publish(DomainEvent event);
}
