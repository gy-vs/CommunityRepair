package com.repair.dto;

import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 更新个人信息请求DTO
 */
@Data
public class UpdateProfileDTO {

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    private String realName;

    private String address;
}
