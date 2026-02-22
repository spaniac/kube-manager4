package com.kubemanager.monitor.application.port.out;

import com.kubemanager.common.core.event.DomainEvent;

public interface MonitorEventPort {

    void publish(DomainEvent event);
}
