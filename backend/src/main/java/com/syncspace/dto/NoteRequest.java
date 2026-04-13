package com.syncspace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class NoteRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;

    private List<String> mediaUrls;

    private String coverUrl;

    private Integer type = 1;

    private List<String> tags;
}
