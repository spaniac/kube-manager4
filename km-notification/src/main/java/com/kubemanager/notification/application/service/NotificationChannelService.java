package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.in.ManageChannelUseCase;
import com.kubemanager.notification.application.port.in.TestChannelUseCase;
import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.application.port.out.EmailSenderPort;
import com.kubemanager.notification.application.port.out.SlackSenderPort;
import com.kubemanager.notification.application.port.out.TelegramSenderPort;
import com.kubemanager.notification.application.port.out.WebhookSenderPort;
import com.kubemanager.notification.domain.exception.NotificationErrorCode;
import com.kubemanager.notification.domain.model.NotificationChannel;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationChannelService implements ManageChannelUseCase, TestChannelUseCase {

    private final ChannelPersistencePort channelPersistencePort;
    private final EmailSenderPort emailSenderPort;
    private final SlackSenderPort slackSenderPort;
    private final WebhookSenderPort webhookSenderPort;
    private final TelegramSenderPort telegramSenderPort;

    @Override
    @Transactional
    public NotificationChannel create(CreateChannelCommand command) {
        if (channelPersistencePort.existsByName(command.name())) {
            throw new ConflictException(NotificationErrorCode.CHANNEL_NAME_DUPLICATE);
        }

        var channel = new NotificationChannel(
                null,
                command.name(),
                command.channelType(),
                command.config(),
                true,
                false,
                command.createdBy(),
                Instant.now(),
                Instant.now()
        );

        NotificationChannel saved = channelPersistencePort.save(channel);
        log.info("Notification channel created: id={}, name={}, type={}",
                saved.id(), saved.name(), saved.type());
        return saved;
    }

    @Override
    @Transactional
    public NotificationChannel update(UpdateChannelCommand command) {
        var channel = findChannel(command.id());

        var updated = new NotificationChannel(
                channel.id(),
                command.name() != null ? command.name() : channel.name(),
                channel.type(),
                command.config() != null ? command.config() : channel.config(),
                command.enabled() != null ? command.enabled() : channel.enabled(),
                channel.verified(),
                channel.createdBy(),
                channel.createdAt(),
                Instant.now()
        );

        NotificationChannel saved = channelPersistencePort.save(updated);
        log.info("Notification channel updated: id={}, name={}", saved.id(), saved.name());
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationChannel getById(Long id) {
        return findChannel(id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<NotificationChannel> list(Pageable pageable) {
        var page = channelPersistencePort.findAll(pageable);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        findChannel(id);
        channelPersistencePort.deleteById(id);
        log.info("Notification channel deleted: id={}", id);
    }

    @Override
    @Transactional
    public void testChannel(Long channelId) {
        var channel = findChannel(channelId);
        String testTitle = "[KubeManager] 알림 채널 테스트";
        String testMessage = "이 메시지는 알림 채널 연결 테스트입니다.";

        try {
            switch (channel.type()) {
                case EMAIL -> emailSenderPort.sendEmail(channel.config(), testTitle, testMessage);
                case SLACK -> slackSenderPort.sendSlackMessage(channel.config(), testTitle, testMessage);
                case WEBHOOK -> webhookSenderPort.sendWebhook(channel.config(), testTitle, testMessage, Map.of());
                case TELEGRAM -> telegramSenderPort.sendTelegramMessage(channel.config(), testTitle, testMessage);
            }

            var verified = new NotificationChannel(
                    channel.id(), channel.name(), channel.type(), channel.config(),
                    channel.enabled(), true, channel.createdBy(),
                    channel.createdAt(), Instant.now()
            );
            channelPersistencePort.save(verified);
            log.info("Channel test succeeded: id={}, name={}", channelId, channel.name());
        } catch (Exception e) {
            log.error("Channel test failed: id={}, name={}, error={}", channelId, channel.name(), e.getMessage());
            throw new KmException(NotificationErrorCode.CHANNEL_TEST_FAILED, e);
        }
    }

    private NotificationChannel findChannel(Long id) {
        return channelPersistencePort.findById(id)
                .orElseThrow(() -> new NotFoundException(NotificationErrorCode.CHANNEL_NOT_FOUND));
    }
}
