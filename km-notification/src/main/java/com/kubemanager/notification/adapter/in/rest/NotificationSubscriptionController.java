package com.kubemanager.notification.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.context.UserContext;
import com.kubemanager.notification.adapter.in.rest.dto.CreateSubscriptionRequest;
import com.kubemanager.notification.adapter.in.rest.dto.NotificationHistoryResponse;
import com.kubemanager.notification.adapter.in.rest.dto.SubscriptionResponse;
import com.kubemanager.notification.adapter.in.rest.dto.UpdateSubscriptionRequest;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.GetNotificationHistoryUseCase;
import com.kubemanager.notification.application.port.in.ManageSubscriptionUseCase;

import com.kubemanager.common.core.dto.PageRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationSubscriptionController {

    private final ManageSubscriptionUseCase manageSubscriptionUseCase;
    private final GetNotificationHistoryUseCase getNotificationHistoryUseCase;
    private final NotificationRestMapper mapper;

    // === Subscriptions ===

    @GetMapping("/subscriptions")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> listSubscriptions() {
        var userContext = UserContext.current();
        Long userId = userContext != null ? Long.parseLong(userContext.userId()) : 0L;

        var subscriptions = manageSubscriptionUseCase.listByUser(userId);
        var response = subscriptions.stream().map(mapper::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.of(response));
    }

    @PostMapping("/subscriptions")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> createSubscription(
            @Valid @RequestBody CreateSubscriptionRequest request) {

        var userContext = UserContext.current();
        Long userId = userContext != null ? Long.parseLong(userContext.userId()) : 0L;

        var command = new ManageSubscriptionUseCase.CreateSubscriptionCommand(
                userId, request.eventPattern(), request.channelId());
        var subscription = manageSubscriptionUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(subscription)));
    }

    @PutMapping("/subscriptions/{subscriptionId}")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> updateSubscription(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody UpdateSubscriptionRequest request) {

        var command = new ManageSubscriptionUseCase.UpdateSubscriptionCommand(
                subscriptionId, request.eventPattern(), request.enabled());
        var subscription = manageSubscriptionUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(subscription)));
    }

    @DeleteMapping("/subscriptions/{subscriptionId}")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long subscriptionId) {
        manageSubscriptionUseCase.delete(subscriptionId);
        return ResponseEntity.noContent().build();
    }

    // === History ===

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PageResponse<NotificationHistoryResponse>>> getHistory(
            @Valid PageRequest pageRequest,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String status) {

        var result = getNotificationHistoryUseCase.search(
                pageRequest.toSpringPageable(), eventType, status);
        var mapped = new PageResponse<>(
                result.items().stream().map(mapper::toResponse).toList(),
                result.page(),
                result.size(),
                result.totalItems(),
                result.totalPages(),
                result.hasNext(),
                result.hasPrevious()
        );
        return ResponseEntity.ok(ApiResponse.ofPage(mapped));
    }
}
