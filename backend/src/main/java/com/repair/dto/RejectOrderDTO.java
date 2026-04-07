package com.repair.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 拒绝接单请求DTO
 */
@Data
public class RejectOrderDTO {

    @NotBlank(message = "拒绝理由不能为空")
    private String reason;
}
