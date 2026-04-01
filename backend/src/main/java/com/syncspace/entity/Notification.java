package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long fromUserId;

    private String type;

    private Long targetId;

    private String targetType;

    private String content;

    private Boolean isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String fromUsername;

    @TableField(exist = false)
    private String fromAvatar;

    @TableField(exist = false)
    private String targetTitle;
}
