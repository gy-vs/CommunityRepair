package com.repair.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 派单请求DTO
 */
@Data
public class AssignOrderDTO {

    @NotNull(message = "维修人员ID不能为空")
    private Long technicianId;
}
