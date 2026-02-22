package com.kubemanager.notification.application.port.out;

import java.util.Map;

public interface TelegramSenderPort {

    void sendTelegramMessage(Map<String, String> channelConfig, String title, String message);
}
