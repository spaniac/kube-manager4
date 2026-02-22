package com.kubemanager.notification.application.port.out;

import com.kubemanager.notification.domain.model.NotificationChannel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ChannelPersistencePort {

    NotificationChannel save(NotificationChannel channel);

    Optional<NotificationChannel> findById(Long id);

    Page<NotificationChannel> findAll(Pageable pageable);

    boolean existsByName(String name);

    void deleteById(Long id);
}
