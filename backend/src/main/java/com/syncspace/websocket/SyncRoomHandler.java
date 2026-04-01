package com.syncspace.websocket;

import com.syncspace.security.JwtTokenProvider;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;

@Controller
public class SyncRoomHandler {

    private final SimpMessagingTemplate messagingTemplate;
    private final JwtTokenProvider jwtTokenProvider;

    public SyncRoomHandler(SimpMessagingTemplate messagingTemplate, JwtTokenProvider jwtTokenProvider) {
        this.messagingTemplate = messagingTemplate;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @MessageMapping("/room/{roomId}/play")
    public void handlePlay(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "PLAY");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/pause")
    public void handlePause(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "PAUSE");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/seek")
    public void handleSeek(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "SEEK");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/sync")
    public void handleSync(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "SYNC");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/join")
    public void handleJoin(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "JOIN");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/leave")
    public void handleLeave(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "LEAVE");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }

    @MessageMapping("/room/{roomId}/danmaku")
    public void handleDanmaku(@DestinationVariable Long roomId, Map<String, Object> message) {
        message.put("type", "DANMAKU");
        message.put("timestamp", System.currentTimeMillis());
        messagingTemplate.convertAndSend("/topic/room/" + roomId, message);
    }
}
