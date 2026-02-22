package com.kubemanager.notification.adapter.out.sender;

import com.kubemanager.notification.application.port.out.TelegramSenderPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class TelegramSenderAdapter implements TelegramSenderPort {

    private static final String TELEGRAM_API_URL = "https://api.telegram.org";

    private final WebClient telegramWebClient;

    @Override
    public void sendTelegramMessage(Map<String, String> channelConfig, String title, String message) {
        String botToken = channelConfig.get("botToken");
        String chatId = channelConfig.get("chatId");

        if (botToken == null || botToken.isBlank() || chatId == null || chatId.isBlank()) {
            throw new IllegalArgumentException("Telegram botToken and chatId are required");
        }

        try {
            String text = String.format("*%s*\n%s", title, message);
            String url = TELEGRAM_API_URL + "/bot" + botToken + "/sendMessage";

            String payload = String.format("""
                    {"chat_id": "%s", "text": "%s", "parse_mode": "Markdown"}""",
                    escapeJson(chatId), escapeJson(text));

            telegramWebClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .bodyValue(payload)
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Telegram message sent successfully: chatId={}, title={}", chatId, title);
        } catch (Exception e) {
            log.error("Failed to send Telegram message: chatId={}, title={}, error={}",
                    chatId, title, e.getMessage());
            throw new RuntimeException("Telegram sending failed: " + e.getMessage(), e);
        }
    }

    private static String escapeJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}
