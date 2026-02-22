package com.kubemanager.notification.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationChannelRepository extends JpaRepository<NotificationChannelEntity, Long> {

    boolean existsByName(String name);
}
