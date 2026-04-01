package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("danmaku")
public class Danmaku {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roomId;

    private Long userId;

    private String content;

    private String color;

    private Float position;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime sendTime;

    @TableField(exist = false)
    private String username;

    @TableField(exist = false)
    private String avatar;
}
