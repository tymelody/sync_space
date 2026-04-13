package com.syncspace.dto;

import lombok.Data;

@Data
public class UserProfileStats {
    private Long noteCount;
    private Long followerCount;
    private Long followingCount;
    /** 当前访问者是否已关注该用户：0 / 1（viewerId 为空时为 0） */
    private Long isFollowed;
}
