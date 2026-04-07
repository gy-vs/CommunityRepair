package com.repair.dto;

import com.repair.entity.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 更新用户角色请求DTO
 */
@Data
public class UpdateRoleRequest {

    @NotNull(message = "角色不能为空")
    private Role role;
}
