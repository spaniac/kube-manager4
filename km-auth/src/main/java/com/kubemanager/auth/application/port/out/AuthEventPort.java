package com.kubemanager.auth.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface AuthEventPort {

    void publish(DomainEvent event);
}
