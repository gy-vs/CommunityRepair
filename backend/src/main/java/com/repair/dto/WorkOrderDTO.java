package com.repair.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

/**
 * 创建工单请求DTO
 */
@Data
public class WorkOrderDTO {

    @NotBlank(message = "故障类型不能为空")
    private String faultType;

    @NotBlank(message = "故障描述不能为空")
    private String description;

    /**
     * 故障图片URL列表
     */
    private List<String> imageUrls;
}
