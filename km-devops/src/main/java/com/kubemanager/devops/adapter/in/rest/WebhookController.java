package com.kubemanager.devops.adapter.in.rest;

import com.kubemanager.devops.application.port.in.HandleWebhookUseCase;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/devops/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final HandleWebhookUseCase handleWebhookUseCase;

    @PostMapping("/{provider}")
    public ResponseEntity<Void> handleWebhook(
            @PathVariable String provider,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature) {

        handleWebhookUseCase.handle(provider, payload, signature);
        return ResponseEntity.ok().build();
    }
}
