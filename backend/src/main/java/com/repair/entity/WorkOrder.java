package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.repair.entity.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单实体类
 */
@Data
@TableName("work_order")
public class WorkOrder {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单号（唯一）
     */
    private String orderNo;

    /**
     * 报修居民ID
     */
    private Long residentId;

    /**
     * 维修人员ID
     */
    private Long technicianId;

    /**
     * 派单管理员ID
     */
    private Long adminId;

    /**
     * 故障类型
     */
    private String faultType;

    /**
     * 故障描述
     */
    private String description;

    /**
     * 工单状态
     */
    private OrderStatus status;

    /**
     * 拒绝理由
     */
    private String rejectReason;

    /**
     * 派单时间
     */
    private LocalDateTime assignedAt;

    /**
     * 接单时间
     */
    private LocalDateTime acceptedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
