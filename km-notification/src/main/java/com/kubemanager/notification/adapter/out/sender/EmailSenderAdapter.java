package com.kubemanager.notification.adapter.out.sender;

import com.kubemanager.notification.application.port.out.EmailSenderPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class EmailSenderAdapter implements EmailSenderPort {

    private final JavaMailSender mailSender;

    @Override
    public void sendEmail(Map<String, String> channelConfig, String subject, String body) {
        try {
            var message = new SimpleMailMessage();
            message.setFrom(channelConfig.getOrDefault("from", "noreply@kubemanager.io"));
            message.setTo(channelConfig.getOrDefault("to", ""));
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Email sent successfully: subject={}", subject);
        } catch (Exception e) {
            log.error("Failed to send email: subject={}, error={}", subject, e.getMessage());
            throw new RuntimeException("Email sending failed: " + e.getMessage(), e);
        }
    }
}
