package com.kubemanager.notification.domain.event;

import com.kubemanager.common.core.event.DomainEvent;

public class NotificationSent extends DomainEvent {

    private final Long historyId;
    private final Long channelId;
    private final String channelName;
    private final String eventType;
    private final String status;

    public NotificationSent(Long historyId, Long channelId, String channelName,
                            String eventType, String status) {
        super();
        this.historyId = historyId;
        this.channelId = channelId;
        this.channelName = channelName;
        this.eventType = eventType;
        this.status = status;
    }

    @Override
    public String getEventType() {
        return "NOTIFICATION_SENT";
    }

    public Long getHistoryId() { return historyId; }
    public Long getChannelId() { return channelId; }
    public String getChannelName() { return channelName; }
    public String getNotificationEventType() { return eventType; }
    public String getStatus() { return status; }
}
