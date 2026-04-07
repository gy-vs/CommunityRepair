package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.repair.entity.enums.ImageType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工单图片实体类
 */
@Data
@TableName("order_image")
public class OrderImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工单ID
     */
    private Long orderId;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 图片类型
     */
    private ImageType imageType;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
