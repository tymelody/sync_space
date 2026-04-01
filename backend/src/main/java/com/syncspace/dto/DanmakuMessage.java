package com.syncspace.dto;

import lombok.Data;

@Data
public class DanmakuMessage {
    private Long roomId;
    private Long userId;
    private String username;
    private String avatar;
    private String content;
    private String color;
    private Float position;
    private Long timestamp;
}
