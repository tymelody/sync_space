package com.syncspace.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String bio;
    private String tags;
    private Integer gender;
    private Integer noteCount;
    private Integer followerCount;
    private Integer followingCount;
    private Boolean isFollowed;
    private LocalDateTime createTime;
}
