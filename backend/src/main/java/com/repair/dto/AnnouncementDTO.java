package com.repair.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 公告请求DTO
 */
@Data
public class AnnouncementDTO {

    @NotBlank(message = "公告标题不能为空")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;
}
