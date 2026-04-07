package com.repair.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 批量派单请求DTO
 */
@Data
public class BatchAssignDTO {

    @NotEmpty(message = "工单ID列表不能为空")
    private List<Long> orderIds;

    @NotNull(message = "维修人员ID不能为空")
    private Long technicianId;
}
