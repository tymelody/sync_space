package com.syncspace.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.syncspace.dto.RoomMediaCommand;
import com.syncspace.dto.RoomMediaSnapshot;
import com.syncspace.service.DanmakuService;
import com.syncspace.service.RoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class SyncRoomHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(SyncRoomHandler.class);

    private final Map<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final RoomService roomService;
    private final DanmakuService danmakuService;

    public SyncRoomHandler(ObjectMapper objectMapper, RoomService roomService, DanmakuService danmakuService) {
        this.objectMapper = objectMapper;
        this.roomService = roomService;
        this.danmakuService = danmakuService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String roomId = getRoomId(session);
        long roomIdLong = getRoomIdLong(session);
        Long userId = getUserId(session);
        String username = getUsername(session);
        Long hostId = getHostId(session);

        rooms.computeIfAbsent(roomId, k -> new CopyOnWriteArraySet<>()).add(session);
        roomService.addOnlineMember(roomIdLong, userId);

        WebSocketMessage joinMsg = new WebSocketMessage();
        joinMsg.setType("JOIN");
        joinMsg.setUserId(userId);
        joinMsg.setUsername(username);
        broadcast(roomId, joinMsg, session);

        RoomMediaSnapshot snap = roomService.getSnapshotForClient(roomIdLong);
        WebSocketMessage syncMsg = snapshotToWs("STATE_SNAPSHOT", snap, hostId);
        syncMsg.setUserId(userId);
        syncMsg.setUsername(username);
        syncMsg.setData(Map.of(
                "memberCount", roomService.getOnlineMemberCount(roomIdLong),
                "isHost", userId.equals(hostId)
        ));
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(syncMsg)));

        log.info("User {} joined room {}", username, roomId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String roomId = getRoomId(session);
        long roomIdLong = getRoomIdLong(session);
        Long userId = getUserId(session);
        String username = getUsername(session);
        Long hostId = getHostId(session);

        WebSocketMessage wsMsg = objectMapper.readValue(message.getPayload(), WebSocketMessage.class);
        wsMsg.setUserId(userId);
        wsMsg.setUsername(username);

        switch (wsMsg.getType()) {
            case "PLAY" -> {
                if (!userId.equals(hostId)) {
                    sendControlRejected(session, "仅房主可播放");
                    return;
                }
                RoomMediaSnapshot snap = roomService.applyHostCommand(roomIdLong, userId, RoomMediaCommand.PLAY,
                        wsMsg.getCurrentTime(), null);
                broadcast(roomId, snapshotToWs("STATE_SNAPSHOT", snap, hostId), null);
            }
            case "PAUSE" -> {
                if (!userId.equals(hostId)) {
                    sendControlRejected(session, "仅房主可暂停");
                    return;
                }
                RoomMediaSnapshot snap = roomService.applyHostCommand(roomIdLong, userId, RoomMediaCommand.PAUSE,
                        wsMsg.getCurrentTime(), null);
                broadcast(roomId, snapshotToWs("STATE_SNAPSHOT", snap, hostId), null);
            }
            case "SEEK" -> {
                if (!userId.equals(hostId)) {
                    sendControlRejected(session, "仅房主可拖动进度");
                    return;
                }
                RoomMediaSnapshot snap = roomService.applyHostCommand(roomIdLong, userId, RoomMediaCommand.SEEK,
                        wsMsg.getCurrentTime(), null);
                broadcast(roomId, snapshotToWs("STATE_SNAPSHOT", snap, hostId), null);
            }
            case "RATE" -> {
                if (!userId.equals(hostId)) {
                    sendControlRejected(session, "仅房主可调整倍速");
                    return;
                }
                Double rate = wsMsg.getPlaybackRate();
                RoomMediaSnapshot snap = roomService.applyHostCommand(roomIdLong, userId, RoomMediaCommand.RATE,
                        wsMsg.getCurrentTime(), rate);
                broadcast(roomId, snapshotToWs("STATE_SNAPSHOT", snap, hostId), null);
            }
            case "DANMAKU" -> {
                if (userId == null) {
                    return;
                }
                String c = wsMsg.getContent();
                if (c == null || c.isBlank()) {
                    return;
                }
                try {
                    danmakuService.save(roomIdLong, userId, c, wsMsg.getCurrentTime());
                } catch (Exception e) {
                    log.warn("danmaku save failed: {}", e.toString());
                }
                broadcast(roomId, wsMsg, null);
            }
            case "HEARTBEAT" -> {
                roomService.touchRoomActivity(roomIdLong);
                if (!userId.equals(hostId)) {
                    roomService.onViewerHeartbeat(roomIdLong, userId, wsMsg.getCurrentTime())
                            .ifPresent(snap -> {
                                try {
                                    WebSocketMessage force = snapshotToWs("STATE_SNAPSHOT", snap, hostId);
                                    force.setReason("DRIFT_CORRECT");
                                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(force)));
                                } catch (IOException e) {
                                    log.warn("FORCE sync send failed: {}", e.toString());
                                }
                            });
                }
            }
            default -> log.warn("Unknown message type: {}", wsMsg.getType());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String roomId = getRoomId(session);
        long roomIdLong = getRoomIdLong(session);
        Long userId = getUserId(session);
        String username = getUsername(session);

        roomService.removeOnlineMember(roomIdLong, userId);

        Set<WebSocketSession> sessions = rooms.get(roomId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) {
                rooms.remove(roomId);
            }
        }

        try {
            WebSocketMessage leaveMsg = new WebSocketMessage();
            leaveMsg.setType("LEAVE");
            leaveMsg.setUserId(userId);
            leaveMsg.setUsername(username);
            broadcast(roomId, leaveMsg, session);
        } catch (Exception e) {
            log.error("Error broadcasting leave message", e);
        }

        log.info("User {} left room {} (ws close)", username, roomId);
    }

    private WebSocketMessage snapshotToWs(String type, RoomMediaSnapshot s, Long hostId) {
        WebSocketMessage m = new WebSocketMessage();
        m.setType(type);
        m.setRoomId(s.getRoomId());
        m.setHostId(hostId);
        m.setCurrentTime(s.getBaseTime());
        m.setAuthoritativeTime(s.getAuthoritativeTime());
        m.setIsPlaying(s.isPlaying());
        m.setPlaybackRate(s.getPlaybackRate());
        m.setServerNowMs(s.getServerNowMs());
        m.setLastEventAtMs(s.getLastEventAtMs());
        m.setStateVersion(s.getStateVersion());
        return m;
    }

    private void sendControlRejected(WebSocketSession session, String reason) throws IOException {
        WebSocketMessage m = new WebSocketMessage();
        m.setType("CONTROL_REJECTED");
        m.setReason(reason);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(m)));
    }

    private void broadcast(String roomId, WebSocketMessage message, WebSocketSession exclude) {
        Set<WebSocketSession> sessions = rooms.get(roomId);
        if (sessions == null) return;

        String payload;
        try {
            payload = objectMapper.writeValueAsString(message);
        } catch (Exception e) {
            log.error("Failed to serialize message", e);
            return;
        }

        for (WebSocketSession session : sessions) {
            if (session.isOpen() && (exclude == null || !session.equals(exclude))) {
                try {
                    session.sendMessage(new TextMessage(payload));
                } catch (IOException e) {
                    log.error("Failed to send message to session", e);
                }
            }
        }
    }

    private String getRoomId(WebSocketSession session) {
        return (String) session.getAttributes().get("roomId");
    }

    private long getRoomIdLong(WebSocketSession session) {
        Object v = session.getAttributes().get("roomIdLong");
        if (v instanceof Long l) {
            return l;
        }
        return Long.parseLong(getRoomId(session));
    }

    private Long getUserId(WebSocketSession session) {
        return (Long) session.getAttributes().get("userId");
    }

    private String getUsername(WebSocketSession session) {
        return (String) session.getAttributes().get("username");
    }

    private Long getHostId(WebSocketSession session) {
        return (Long) session.getAttributes().get("hostId");
    }
}
