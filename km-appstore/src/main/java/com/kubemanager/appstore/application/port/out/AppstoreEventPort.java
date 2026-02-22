package com.kubemanager.appstore.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface AppstoreEventPort {

    void publish(DomainEvent event);
}
