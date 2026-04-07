package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 验证码实体类
 * 用于存储手机验证码信息，支持密码重置等功能
 */
@Data
@TableName("verification_code")
public class VerificationCode {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 验证码（6位数字）
     */
    private String code;

    /**
     * 验证码类型（如：PASSWORD_RESET）
     */
    private String type;

    /**
     * 过期时间
     */
    private LocalDateTime expiredAt;

    /**
     * 是否已使用: 0-未使用, 1-已使用
     */
    private Integer used;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
