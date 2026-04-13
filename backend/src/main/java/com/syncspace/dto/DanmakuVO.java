package com.syncspace.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DanmakuVO {
    private Long id;
    private String content;
    private String username;
    private String nickname;
    private Double videoTime;
    private LocalDateTime sendTime;
}
