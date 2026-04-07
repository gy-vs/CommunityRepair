package com.repair.security;

import com.repair.entity.enums.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全工具类
 */
public class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户ID
     */
    public static Long getCurrentUserId() {
        UserPrincipal principal = getCurrentUserPrincipal();
        return principal != null ? principal.getUserId() : null;
    }

    /**
     * 获取当前登录用户名
     */
    public static String getCurrentUsername() {
        UserPrincipal principal = getCurrentUserPrincipal();
        return principal != null ? principal.getUsername() : null;
    }

    /**
     * 获取当前登录用户角色
     */
    public static Role getCurrentUserRole() {
        UserPrincipal principal = getCurrentUserPrincipal();
        return principal != null ? principal.getRole() : null;
    }

    /**
     * 获取当前用户主体
     */
    public static UserPrincipal getCurrentUserPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) authentication.getPrincipal();
        }
        return null;
    }

    /**
     * 判断当前用户是否为管理员
     */
    public static boolean isAdmin() {
        return Role.ADMIN.equals(getCurrentUserRole());
    }

    /**
     * 判断当前用户是否为维修人员
     */
    public static boolean isTechnician() {
        return Role.TECHNICIAN.equals(getCurrentUserRole());
    }

    /**
     * 判断当前用户是否为居民
     */
    public static boolean isResident() {
        return Role.RESIDENT.equals(getCurrentUserRole());
    }
}
