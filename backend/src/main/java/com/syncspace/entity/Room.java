package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String roomCode;

    private Long hostId;

    private String title;

    private String mediaUrl;

    private Integer status;

    private Double currentTime;

    private Boolean isPlaying;

    private String password;

    private Integer maxMembers;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private User host;

    @TableField(exist = false)
    private Integer memberCount;
}
