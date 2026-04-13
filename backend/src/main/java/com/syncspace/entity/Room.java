package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String roomCode;

    private String title;

    private Long hostId;

    private String mediaUrl;

    private String mediaTitle;

    private String coverUrl;

    private Integer status;

    @TableField("`current_time`")
    private Double currentTime;

    private Boolean isPlaying;

    private Double playbackRate;

    private String password;

    private Integer maxMembers;

    private Integer memberCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
