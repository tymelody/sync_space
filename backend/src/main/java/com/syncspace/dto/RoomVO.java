package com.syncspace.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomVO {
    private Long id;
    private String roomCode;
    private String title;
    private Long hostId;
    private String hostNickname;
    private String hostAvatar;
    private String mediaUrl;
    private String mediaTitle;
    private String coverUrl;
    private Integer status;
    private Double currentTime;
    private Boolean isPlaying;
    private Double playbackRate;
    private Boolean hasPassword;
    private Integer maxMembers;
    private Integer memberCount;
    private LocalDateTime createTime;
}
