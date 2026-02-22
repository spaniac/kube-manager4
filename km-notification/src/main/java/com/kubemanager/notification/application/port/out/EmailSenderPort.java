package com.kubemanager.notification.application.port.out;

import java.util.Map;

public interface EmailSenderPort {

    void sendEmail(Map<String, String> channelConfig, String subject, String body);
}
