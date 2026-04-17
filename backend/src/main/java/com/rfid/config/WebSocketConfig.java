package com.rfid.config;

import com.rfid.websocket.TagStatusWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final TagStatusWebSocketHandler tagStatusWebSocketHandler;

    public WebSocketConfig(TagStatusWebSocketHandler tagStatusWebSocketHandler) {
        this.tagStatusWebSocketHandler = tagStatusWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(tagStatusWebSocketHandler, "/ws/tag-status")
                .setAllowedOrigins("*");
    }
}
