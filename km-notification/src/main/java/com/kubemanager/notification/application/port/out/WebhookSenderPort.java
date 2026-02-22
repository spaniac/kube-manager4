package com.kubemanager.notification.application.port.out;

import java.util.Map;

public interface WebhookSenderPort {

    void sendWebhook(Map<String, String> channelConfig, String title, String message, Map<String, Object> metadata);
}
