package com.syncspace.dto;

import lombok.Data;

@Data
public class RoomStateMessage {
    private String type;
    private Long roomId;
    private Long userId;
    private Double currentTime;
    private Boolean isPlaying;
    private String mediaUrl;
    private Long timestamp;
}
