package com.kubemanager.notification.adapter.in.rest;

import com.kubemanager.common.core.dto.ApiResponse;
import com.kubemanager.common.core.dto.PageRequest;
import com.kubemanager.common.core.dto.PageResponse;
import com.kubemanager.common.web.context.UserContext;
import com.kubemanager.notification.adapter.in.rest.dto.ChannelResponse;
import com.kubemanager.notification.adapter.in.rest.dto.CreateChannelRequest;
import com.kubemanager.notification.adapter.in.rest.dto.UpdateChannelRequest;
import com.kubemanager.notification.adapter.in.rest.mapper.NotificationRestMapper;
import com.kubemanager.notification.application.port.in.ManageChannelUseCase;
import com.kubemanager.notification.application.port.in.TestChannelUseCase;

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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications/channels")
@RequiredArgsConstructor
public class NotificationChannelController {

    private final ManageChannelUseCase manageChannelUseCase;
    private final TestChannelUseCase testChannelUseCase;
    private final NotificationRestMapper mapper;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ChannelResponse>>> listChannels(
            @Valid PageRequest pageRequest) {

        var result = manageChannelUseCase.list(pageRequest.toSpringPageable());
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

    @PostMapping
    public ResponseEntity<ApiResponse<ChannelResponse>> createChannel(
            @Valid @RequestBody CreateChannelRequest request) {

        var userContext = UserContext.current();
        Long createdBy = userContext != null ? Long.parseLong(userContext.userId()) : 0L;

        var command = new ManageChannelUseCase.CreateChannelCommand(
                request.name(), request.channelType(), request.config(), createdBy);
        var channel = manageChannelUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.of(mapper.toResponse(channel)));
    }

    @GetMapping("/{channelId}")
    public ResponseEntity<ApiResponse<ChannelResponse>> getChannel(
            @PathVariable Long channelId) {

        var channel = manageChannelUseCase.getById(channelId);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(channel)));
    }

    @PutMapping("/{channelId}")
    public ResponseEntity<ApiResponse<ChannelResponse>> updateChannel(
            @PathVariable Long channelId,
            @Valid @RequestBody UpdateChannelRequest request) {

        var command = new ManageChannelUseCase.UpdateChannelCommand(
                channelId, request.name(), request.config(), request.enabled());
        var channel = manageChannelUseCase.update(command);
        return ResponseEntity.ok(ApiResponse.of(mapper.toResponse(channel)));
    }

    @DeleteMapping("/{channelId}")
    public ResponseEntity<Void> deleteChannel(@PathVariable Long channelId) {
        manageChannelUseCase.delete(channelId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{channelId}/test")
    public ResponseEntity<Void> testChannel(@PathVariable Long channelId) {
        testChannelUseCase.testChannel(channelId);
        return ResponseEntity.ok().build();
    }
}
