package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.KmException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.in.ManageChannelUseCase;
import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.application.port.out.EmailSenderPort;
import com.kubemanager.notification.application.port.out.SlackSenderPort;
import com.kubemanager.notification.application.port.out.TelegramSenderPort;
import com.kubemanager.notification.application.port.out.WebhookSenderPort;
import com.kubemanager.notification.domain.model.ChannelType;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationChannelServiceTest {

    @Mock
    private ChannelPersistencePort channelPersistencePort;

    @Mock
    private EmailSenderPort emailSenderPort;

    @Mock
    private SlackSenderPort slackSenderPort;

    @Mock
    private WebhookSenderPort webhookSenderPort;

    @Mock
    private TelegramSenderPort telegramSenderPort;

    @InjectMocks
    private NotificationChannelService channelService;

    @Test
    void create_shouldSucceed_whenNameIsUnique() {
        var command = new ManageChannelUseCase.CreateChannelCommand(
                "new-channel", ChannelType.SLACK, Map.of("webhookUrl", "https://test"), 1L);
        var saved = TestFixtures.aChannel(1L, "new-channel");

        when(channelPersistencePort.existsByName("new-channel")).thenReturn(false);
        when(channelPersistencePort.save(any())).thenReturn(saved);

        var result = channelService.create(command);

        assertThat(result.name()).isEqualTo("new-channel");
        verify(channelPersistencePort).save(any());
    }

    @Test
    void create_shouldThrowConflict_whenNameAlreadyExists() {
        var command = new ManageChannelUseCase.CreateChannelCommand(
                "existing-channel", ChannelType.SLACK, Map.of(), 1L);

        when(channelPersistencePort.existsByName("existing-channel")).thenReturn(true);

        assertThatThrownBy(() -> channelService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void getById_shouldReturnChannel_whenExists() {
        var channel = TestFixtures.aChannel(1L, "ch");
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));

        var result = channelService.getById(1L);

        assertThat(result.id()).isEqualTo(1L);
    }

    @Test
    void getById_shouldThrowNotFound_whenNotExists() {
        when(channelPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> channelService.getById(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_shouldUpdateNameAndConfig() {
        var existing = TestFixtures.aChannel(1L, "old-name");
        var command = new ManageChannelUseCase.UpdateChannelCommand(
                1L, "new-name", Map.of("key", "value"), null);

        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = channelService.update(command);

        assertThat(result.name()).isEqualTo("new-name");
        assertThat(result.config()).containsEntry("key", "value");
    }

    @Test
    void update_shouldKeepExistingValues_whenCommandFieldsAreNull() {
        var existing = TestFixtures.aChannel(1L, "keep-name");
        var command = new ManageChannelUseCase.UpdateChannelCommand(1L, null, null, null);

        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = channelService.update(command);

        assertThat(result.name()).isEqualTo("keep-name");
    }

    @Test
    void delete_shouldSucceed_whenChannelExists() {
        var channel = TestFixtures.aChannel(1L, "ch");
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));

        channelService.delete(1L);

        verify(channelPersistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenChannelNotExists() {
        when(channelPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> channelService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void list_shouldReturnPageResponse() {
        var channels = List.of(TestFixtures.aChannel(1L, "ch1"));
        Page<com.kubemanager.notification.domain.model.NotificationChannel> page =
                new PageImpl<>(channels, PageRequest.of(0, 20), 1);
        when(channelPersistencePort.findAll(any())).thenReturn(page);

        var result = channelService.list(PageRequest.of(0, 20));

        assertThat(result.items()).hasSize(1);
    }

    @Test
    void testChannel_shouldMarkAsVerified_whenSlackSendSucceeds() {
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        channelService.testChannel(1L);

        verify(slackSenderPort).sendSlackMessage(anyMap(), anyString(), anyString());
        verify(channelPersistencePort).save(any());
    }

    @Test
    void testChannel_shouldThrowKmException_whenSendFails() {
        var channel = TestFixtures.aChannel(1L, "slack-ch", ChannelType.SLACK);
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        doThrow(new RuntimeException("Send failed"))
                .when(slackSenderPort).sendSlackMessage(anyMap(), anyString(), anyString());

        assertThatThrownBy(() -> channelService.testChannel(1L))
                .isInstanceOf(KmException.class);
    }

    @Test
    void testChannel_shouldCallEmailSender_forEmailChannel() {
        var channel = TestFixtures.aChannel(1L, "email-ch", ChannelType.EMAIL);
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        channelService.testChannel(1L);

        verify(emailSenderPort).sendEmail(anyMap(), anyString(), anyString());
    }

    @Test
    void testChannel_shouldCallWebhookSender_forWebhookChannel() {
        var channel = TestFixtures.aChannel(1L, "webhook-ch", ChannelType.WEBHOOK);
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        channelService.testChannel(1L);

        verify(webhookSenderPort).sendWebhook(anyMap(), anyString(), anyString(), anyMap());
    }

    @Test
    void testChannel_shouldCallTelegramSender_forTelegramChannel() {
        var channel = TestFixtures.aChannel(1L, "telegram-ch", ChannelType.TELEGRAM);
        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(channelPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        channelService.testChannel(1L);

        verify(telegramSenderPort).sendTelegramMessage(anyMap(), anyString(), anyString());
    }
}
