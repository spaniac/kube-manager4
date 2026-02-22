package com.kubemanager.notification.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationSubscriptionRepository extends JpaRepository<NotificationSubscriptionEntity, Long> {

    List<NotificationSubscriptionEntity> findByUserId(Long userId);

    @Query("SELECT s FROM NotificationSubscriptionEntity s WHERE s.enabled = true AND :eventType LIKE REPLACE(s.eventPattern, '*', '%')")
    List<NotificationSubscriptionEntity> findEnabledMatchingEvent(@Param("eventType") String eventType);

    boolean existsByUserIdAndEventPatternAndChannelId(Long userId, String eventPattern, Long channelId);
}
