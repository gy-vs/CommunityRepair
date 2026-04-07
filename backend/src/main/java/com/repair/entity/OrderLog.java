package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.repair.entity.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单状态日志实体类
 */
@Data
@TableName("order_log")
public class OrderLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单ID
     */
    private Long orderId;

    /**
     * 原状态
     */
    private OrderStatus fromStatus;

    /**
     * 新状态
     */
    private OrderStatus toStatus;

    /**
     * 操作人ID
     */
    private Long operatorId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
