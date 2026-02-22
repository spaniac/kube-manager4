package com.kubemanager.notification.application.port.out;

import java.util.Map;

public interface SlackSenderPort {

    void sendSlackMessage(Map<String, String> channelConfig, String title, String message);
}
