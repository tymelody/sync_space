package com.syncspace.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CreateRoomRequest {
    @NotBlank(message = "房间标题不能为空")
    private String title;

    private String mediaUrl;

    private String password;

    private Integer maxMembers;
}
