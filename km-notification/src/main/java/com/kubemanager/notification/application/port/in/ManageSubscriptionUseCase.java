package com.kubemanager.notification.application.port.in;

import com.kubemanager.notification.domain.model.NotificationSubscription;

import java.util.List;

public interface ManageSubscriptionUseCase {

    record CreateSubscriptionCommand(
            Long userId,
            String eventPattern,
            Long channelId
    ) {}

    record UpdateSubscriptionCommand(
            Long id,
            String eventPattern,
            Boolean enabled
    ) {}

    NotificationSubscription create(CreateSubscriptionCommand command);

    NotificationSubscription update(UpdateSubscriptionCommand command);

    List<NotificationSubscription> listByUser(Long userId);

    void delete(Long id);
}
