package com.kubemanager.notification.adapter.out.sender;

import com.kubemanager.common.core.util.JsonUtils;
import com.kubemanager.notification.application.port.out.WebhookSenderPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebhookSenderAdapter implements WebhookSenderPort {

    private final WebClient webhookWebClient;

    @Override
    public void sendWebhook(Map<String, String> channelConfig, String title, String message,
                            Map<String, Object> metadata) {
        String url = channelConfig.get("url");
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("Webhook url is required");
        }

        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("title", title);
            payload.put("message", message);
            payload.put("metadata", metadata);

            var request = webhookWebClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json");

            String headersJson = channelConfig.get("headers");
            if (headersJson != null && !headersJson.isBlank()) {
                @SuppressWarnings("unchecked")
                Map<String, String> headers = JsonUtils.fromJson(headersJson, Map.class);
                headers.forEach(request::header);
            }

            request.bodyValue(JsonUtils.toJson(payload))
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Webhook sent successfully: url={}, title={}", url, title);
        } catch (Exception e) {
            log.error("Failed to send webhook: url={}, title={}, error={}", url, title, e.getMessage());
            throw new RuntimeException("Webhook sending failed: " + e.getMessage(), e);
        }
    }
}
