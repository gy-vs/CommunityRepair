package com.repair.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 工单状态枚举
 */
@Getter
public enum OrderStatus {
    PENDING("PENDING", "待派单"),
    ASSIGNED("ASSIGNED", "已派单"),
    IN_PROGRESS("IN_PROGRESS", "维修中"),
    COMPLETED("COMPLETED", "已完成");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    OrderStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 验证状态转换是否合法
     * 状态流转规则：
     * - 待派单 → 已派单（管理员派单）
     * - 已派单 → 维修中（维修人员接单）
     * - 已派单 → 待派单（维修人员拒绝）
     * - 维修中 → 已完成（维修人员完成）
     */
    public boolean canTransitionTo(OrderStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == ASSIGNED;
            case ASSIGNED -> target == IN_PROGRESS || target == PENDING;
            case IN_PROGRESS -> target == COMPLETED || target == ASSIGNED;
            case COMPLETED -> false;
        };
    }

    public static OrderStatus fromCode(String code) {
        for (OrderStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown status code: " + code);
    }
}
