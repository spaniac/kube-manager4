package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.exception.ConflictException;
import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.in.ManageSubscriptionUseCase;
import com.kubemanager.notification.application.port.out.ChannelPersistencePort;
import com.kubemanager.notification.application.port.out.SubscriptionPersistencePort;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationSubscriptionServiceTest {

    @Mock
    private SubscriptionPersistencePort subscriptionPersistencePort;

    @Mock
    private ChannelPersistencePort channelPersistencePort;

    @InjectMocks
    private NotificationSubscriptionService subscriptionService;

    @Test
    void create_shouldSucceed_whenChannelExistsAndNoDuplicate() {
        var command = new ManageSubscriptionUseCase.CreateSubscriptionCommand(1L, "cluster.*", 1L);
        var channel = TestFixtures.aChannel(1L, "ch");
        var saved = TestFixtures.aSubscription(1L, 1L, 1L);

        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(subscriptionPersistencePort.existsByUserIdAndEventPatternAndChannelId(1L, "cluster.*", 1L))
                .thenReturn(false);
        when(subscriptionPersistencePort.save(any())).thenReturn(saved);

        var result = subscriptionService.create(command);

        assertThat(result.userId()).isEqualTo(1L);
        assertThat(result.eventPattern()).isEqualTo("cluster.*");
        verify(subscriptionPersistencePort).save(any());
    }

    @Test
    void create_shouldThrowNotFound_whenChannelNotExists() {
        var command = new ManageSubscriptionUseCase.CreateSubscriptionCommand(1L, "cluster.*", 99L);

        when(channelPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.create(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void create_shouldThrowConflict_whenDuplicateExists() {
        var command = new ManageSubscriptionUseCase.CreateSubscriptionCommand(1L, "cluster.*", 1L);
        var channel = TestFixtures.aChannel(1L, "ch");

        when(channelPersistencePort.findById(1L)).thenReturn(Optional.of(channel));
        when(subscriptionPersistencePort.existsByUserIdAndEventPatternAndChannelId(1L, "cluster.*", 1L))
                .thenReturn(true);

        assertThatThrownBy(() -> subscriptionService.create(command))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void update_shouldUpdateEventPatternAndEnabled() {
        var existing = TestFixtures.aSubscription(1L, 1L, 1L);
        var command = new ManageSubscriptionUseCase.UpdateSubscriptionCommand(1L, "monitor.*", false);

        when(subscriptionPersistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(subscriptionPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = subscriptionService.update(command);

        assertThat(result.eventPattern()).isEqualTo("monitor.*");
        assertThat(result.enabled()).isFalse();
    }

    @Test
    void update_shouldKeepExistingValues_whenCommandFieldsAreNull() {
        var existing = TestFixtures.aSubscription(1L, 1L, 1L);
        var command = new ManageSubscriptionUseCase.UpdateSubscriptionCommand(1L, null, null);

        when(subscriptionPersistencePort.findById(1L)).thenReturn(Optional.of(existing));
        when(subscriptionPersistencePort.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = subscriptionService.update(command);

        assertThat(result.eventPattern()).isEqualTo("cluster.*");
        assertThat(result.enabled()).isTrue();
    }

    @Test
    void update_shouldThrowNotFound_whenSubscriptionNotExists() {
        var command = new ManageSubscriptionUseCase.UpdateSubscriptionCommand(99L, null, null);

        when(subscriptionPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.update(command))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void listByUser_shouldReturnAllSubscriptions() {
        var subscriptions = List.of(
                TestFixtures.aSubscription(1L, 1L, 1L),
                TestFixtures.aSubscription(2L, 1L, 2L)
        );
        when(subscriptionPersistencePort.findByUserId(1L)).thenReturn(subscriptions);

        var result = subscriptionService.listByUser(1L);

        assertThat(result).hasSize(2);
    }

    @Test
    void delete_shouldSucceed_whenSubscriptionExists() {
        var subscription = TestFixtures.aSubscription(1L, 1L, 1L);
        when(subscriptionPersistencePort.findById(1L)).thenReturn(Optional.of(subscription));

        subscriptionService.delete(1L);

        verify(subscriptionPersistencePort).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFound_whenSubscriptionNotExists() {
        when(subscriptionPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subscriptionService.delete(99L))
                .isInstanceOf(NotFoundException.class);
    }
}
