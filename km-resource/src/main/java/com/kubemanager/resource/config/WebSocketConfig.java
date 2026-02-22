package com.kubemanager.resource.config;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final WebSocketHandler podExecWebSocketHandler;

    public WebSocketConfig(@Qualifier("podExecWebSocketHandler") WebSocketHandler podExecWebSocketHandler) {
        this.podExecWebSocketHandler = podExecWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(podExecWebSocketHandler,
                        "/api/v1/clusters/*/k8s/namespaces/*/pods/*/exec")
                .setAllowedOrigins("*");
    }
}
