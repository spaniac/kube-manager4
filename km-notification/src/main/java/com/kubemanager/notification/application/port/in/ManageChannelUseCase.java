package com.kubemanager.notification.application.port.in;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.domain.model.NotificationChannel;

import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface ManageChannelUseCase {

    record CreateChannelCommand(
            String name,
            ChannelType channelType,
            Map<String, String> config,
            Long createdBy
    ) {}

    record UpdateChannelCommand(
            Long id,
            String name,
            Map<String, String> config,
            Boolean enabled
    ) {}

    NotificationChannel create(CreateChannelCommand command);

    NotificationChannel update(UpdateChannelCommand command);

    NotificationChannel getById(Long id);

    PageResponse<NotificationChannel> list(Pageable pageable);

    void delete(Long id);
}
