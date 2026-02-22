package com.kubemanager.notification.adapter.in.rest.mapper;

import com.kubemanager.notification.adapter.in.rest.dto.ChannelResponse;
import com.kubemanager.notification.adapter.in.rest.dto.InAppNotificationResponse;
import com.kubemanager.notification.adapter.in.rest.dto.NotificationHistoryResponse;
import com.kubemanager.notification.adapter.in.rest.dto.SubscriptionResponse;
import com.kubemanager.notification.domain.model.InAppNotification;
import com.kubemanager.notification.domain.model.NotificationChannel;
import com.kubemanager.notification.domain.model.NotificationHistory;
import com.kubemanager.notification.domain.model.NotificationSubscription;

import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationRestMapper {

    default ChannelResponse toResponse(NotificationChannel channel) {
        if (channel == null) return null;
        return new ChannelResponse(
                channel.id(),
                channel.name(),
                channel.type(),
                channel.enabled(),
                channel.verified(),
                channel.createdBy(),
                channel.createdAt(),
                channel.updatedAt()
        );
    }

    default SubscriptionResponse toResponse(NotificationSubscription subscription) {
        if (subscription == null) return null;
        return new SubscriptionResponse(
                subscription.id(),
                subscription.userId(),
                subscription.eventPattern(),
                subscription.channelId(),
                subscription.enabled(),
                subscription.createdAt(),
                subscription.updatedAt()
        );
    }

    default NotificationHistoryResponse toResponse(NotificationHistory history) {
        if (history == null) return null;
        return new NotificationHistoryResponse(
                history.id(),
                history.channelId(),
                history.channelName(),
                history.channelType(),
                history.eventType(),
                history.eventSource(),
                history.severity(),
                history.title(),
                history.message(),
                history.status(),
                history.errorMessage(),
                history.retryCount(),
                history.sentAt(),
                history.createdAt()
        );
    }

    default InAppNotificationResponse toResponse(InAppNotification notification) {
        if (notification == null) return null;
        return new InAppNotificationResponse(
                notification.id(),
                notification.userId(),
                notification.title(),
                notification.message(),
                notification.severity(),
                notification.eventType(),
                notification.link(),
                notification.read(),
                notification.createdAt()
        );
    }
}
