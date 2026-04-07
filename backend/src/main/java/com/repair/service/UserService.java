package com.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.CreateTechnicianDTO;
import com.repair.dto.UpdateProfileDTO;
import com.repair.entity.enums.Role;
import com.repair.vo.UserVO;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 获取用户列表
     */
    IPage<UserVO> getUsers(int page, int size, Role role, Integer status, String keyword);

    /**
     * 创建维修人员账号
     */
    UserVO createTechnician(CreateTechnicianDTO dto);

    /**
     * 更新用户状态
     */
    UserVO updateStatus(Long userId, Integer status);

    /**
     * 更新维修人员技能
     */
    UserVO updateSkills(Long userId, List<String> skills);

    /**
     * 更新个人信息
     */
    UserVO updateProfile(UpdateProfileDTO dto);

    /**
     * 获取所有维修人员列表
     */
    List<UserVO> getTechnicians();

    /**
     * 获取维修人员列表（支持技能筛选）
     * @param skill 技能代码（可选），如果为空则返回所有维修人员
     * @return 维修人员列表
     */
    List<UserVO> getTechnicians(String skill);

    /**
     * 根据手机号获取用户
     * @param phone 手机号
     * @return 用户实体，如果不存在返回null
     */
    com.repair.entity.User getByPhone(String phone);

    /**
     * 更新用户密码
     * @param phone 手机号
     * @param newPassword 新密码（明文，将被加密存储）
     */
    void updatePassword(String phone, String newPassword);
}
