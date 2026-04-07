package com.repair.vo;

import com.repair.entity.User;
import com.repair.entity.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户视图对象
 */
@Data
public class UserVO {

    private Long id;
    private String username;
    private String phone;
    private String realName;
    private String address;
    /**
     * 技能列表（仅维修人员角色使用）
     */
    private List<String> skills;
    private Role role;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static UserVO fromEntity(User user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setPhone(user.getPhone());
        vo.setRealName(user.getRealName());
        vo.setAddress(user.getAddress());
        vo.setSkills(user.getSkillList());
        vo.setRole(user.getRole());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());
        vo.setUpdatedAt(user.getUpdatedAt());
        return vo;
    }
}
