package com.syncspace.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CreateNoteRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    private String mediaUrls;

    private Integer type;

    private String tags;
}
