package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room_member")
public class RoomMember {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long roomId;

    private Long userId;

    private Integer role;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime joinTime;
}
