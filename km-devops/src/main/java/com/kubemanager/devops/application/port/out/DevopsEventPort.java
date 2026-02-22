package com.kubemanager.devops.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface DevopsEventPort {

    void publish(DomainEvent event);
}
