package com.syncspace.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("note_comment")
public class NoteComment {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long noteId;

    private Long userId;

    private Long parentId;

    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableLogic
    private Integer deleted;
}
