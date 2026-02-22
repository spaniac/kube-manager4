package com.kubemanager.notification.adapter.out.sender;

import com.kubemanager.notification.application.port.out.SlackSenderPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class SlackSenderAdapter implements SlackSenderPort {

    private final WebClient slackWebClient;

    @Override
    public void sendSlackMessage(Map<String, String> channelConfig, String title, String message) {
        String webhookUrl = channelConfig.get("webhookUrl");
        if (webhookUrl == null || webhookUrl.isBlank()) {
            throw new IllegalArgumentException("Slack webhookUrl is required");
        }

        try {
            String payload = String.format("""
                    {"text": "*%s*\\n%s"}""", escapeJson(title), escapeJson(message));

            slackWebClient.post()
                    .uri(webhookUrl)
                    .header("Content-Type", "application/json")
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Slack message sent successfully: title={}", title);
        } catch (Exception e) {
            log.error("Failed to send Slack message: title={}, error={}", title, e.getMessage());
            throw new RuntimeException("Slack sending failed: " + e.getMessage(), e);
        }
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
