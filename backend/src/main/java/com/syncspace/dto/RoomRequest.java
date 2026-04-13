package com.syncspace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RoomRequest {
    @NotBlank(message = "房间名称不能为空")
    private String title;

    private String mediaUrl;

    private String mediaTitle;

    private String coverUrl;

    private String password;

    private Integer maxMembers = 20;
}
