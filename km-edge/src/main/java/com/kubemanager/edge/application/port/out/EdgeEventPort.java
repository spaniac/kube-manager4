package com.kubemanager.edge.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface EdgeEventPort {

    void publish(DomainEvent event);
}
