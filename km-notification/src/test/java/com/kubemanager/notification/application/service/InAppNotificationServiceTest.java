package com.kubemanager.notification.application.service;

import com.kubemanager.common.core.exception.NotFoundException;
import com.kubemanager.notification.application.port.out.InAppNotificationPersistencePort;
import com.kubemanager.notification.support.TestFixtures;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InAppNotificationServiceTest {

    @Mock
    private InAppNotificationPersistencePort inAppNotificationPersistencePort;

    @InjectMocks
    private InAppNotificationService inAppNotificationService;

    @Test
    void getUserNotifications_shouldReturnPageResponse() {
        var notifications = List.of(TestFixtures.anInAppNotification());
        var page = new PageImpl<>(notifications, PageRequest.of(0, 20), 1);
        when(inAppNotificationPersistencePort.findByUserId(eq(1L), any())).thenReturn(page);

        var result = inAppNotificationService.getUserNotifications(1L, PageRequest.of(0, 20));

        assertThat(result.items()).hasSize(1);
    }

    @Test
    void getUnreadCount_shouldReturnCount() {
        when(inAppNotificationPersistencePort.countUnreadByUserId(1L)).thenReturn(5L);

        var result = inAppNotificationService.getUnreadCount(1L);

        assertThat(result).isEqualTo(5L);
    }

    @Test
    void markAsRead_shouldSucceed_whenNotificationBelongsToUser() {
        var notification = TestFixtures.anInAppNotification(1L, 1L, false);
        when(inAppNotificationPersistencePort.findById(1L)).thenReturn(Optional.of(notification));

        inAppNotificationService.markAsRead(1L, 1L);

        verify(inAppNotificationPersistencePort).markAsRead(1L);
    }

    @Test
    void markAsRead_shouldThrowNotFound_whenNotificationDoesNotBelongToUser() {
        var notification = TestFixtures.anInAppNotification(1L, 2L, false);
        when(inAppNotificationPersistencePort.findById(1L)).thenReturn(Optional.of(notification));

        assertThatThrownBy(() -> inAppNotificationService.markAsRead(1L, 99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void markAsRead_shouldThrowNotFound_whenNotificationNotExists() {
        when(inAppNotificationPersistencePort.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inAppNotificationService.markAsRead(99L, 1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void markAllAsRead_shouldDelegateToPersistencePort() {
        inAppNotificationService.markAllAsRead(1L);

        verify(inAppNotificationPersistencePort).markAllAsReadByUserId(1L);
    }

    @Test
    void subscribe_shouldReturnSseEmitter() {
        when(inAppNotificationPersistencePort.countUnreadByUserId(1L)).thenReturn(3L);

        var emitter = inAppNotificationService.subscribe(1L);

        assertThat(emitter).isNotNull();
    }

    @Test
    void removeEmitter_shouldNotThrow_whenNoEmitterExists() {
        // Should not throw even when no emitter is registered
        inAppNotificationService.removeEmitter(99L);
    }
}
