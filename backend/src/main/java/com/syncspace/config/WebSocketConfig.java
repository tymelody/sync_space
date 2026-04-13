package com.syncspace.config;

import com.syncspace.websocket.SyncRoomHandler;
import com.syncspace.websocket.WebSocketAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final SyncRoomHandler syncRoomHandler;
    private final WebSocketAuthInterceptor authInterceptor;

    public WebSocketConfig(SyncRoomHandler syncRoomHandler, WebSocketAuthInterceptor authInterceptor) {
        this.syncRoomHandler = syncRoomHandler;
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(syncRoomHandler, "/ws/sync-room/{roomId}")
                .addInterceptors(authInterceptor)
                .setAllowedOrigins("*");
    }
}
