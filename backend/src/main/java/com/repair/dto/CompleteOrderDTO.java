package com.repair.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 完成工单请求DTO
 */
@Data
public class CompleteOrderDTO {

    @NotEmpty(message = "完成图片不能为空")
    private List<String> imageUrls;
}
