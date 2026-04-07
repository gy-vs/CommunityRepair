package com.repair.security;

import com.repair.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 用户主体信息
 */
@Data
@AllArgsConstructor
public class UserPrincipal {

    private Long userId;
    private String username;
    private Role role;
}
