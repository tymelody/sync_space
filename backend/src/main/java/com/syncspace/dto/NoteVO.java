package com.syncspace.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoteVO {
    private Long id;
    private Long userId;
    private String username;
    private String nickname;
    private String userAvatar;
    private String title;
    private String content;
    private String mediaUrls;
    private String coverUrl;
    private Integer type;
    private String tags;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private Integer viewCount;
    private Boolean isLiked;
    private Boolean isCollected;
    private LocalDateTime createTime;
}
