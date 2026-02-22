package com.kubemanager.devops.application.port.in;

import java.util.Map;

public interface HandleWebhookUseCase {

    void handle(String provider, Map<String, Object> payload, String signature);
}
