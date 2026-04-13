package com.syncspace.websocket;

import lombok.Data;

@Data
public class WebSocketMessage {
    private String type;
    private Long userId;
    private String username;
    private Double currentTime;
    /** 与 STATE_SNAPSHOT 一致：权威播放头（秒） */
    private Double authoritativeTime;
    private Boolean isPlaying;
    private Double playbackRate;
    private Long serverNowMs;
    private Long lastEventAtMs;
    private Long stateVersion;
    private Long hostId;
    private String reason;
    private String content;
    private Long roomId;
    private Object data;

    public static WebSocketMessage of(String type) {
        WebSocketMessage msg = new WebSocketMessage();
        msg.setType(type);
        return msg;
    }
}
