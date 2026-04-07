package com.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.repair.entity.User;
import com.repair.entity.enums.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据技能代码查询维修人员
     * 技能存储在skills字段中，格式为JSON数组，如：["ELECTRICAL", "PLUMBING"]
     * 使用LIKE匹配技能代码
     * 
     * @param skillCode 技能代码（如 ELECTRICAL, PLUMBING 等）
     * @return 具有该技能的维修人员列表
     */
    @Select("SELECT * FROM user WHERE role = 'TECHNICIAN' AND status = 1 " +
            "AND skills LIKE CONCAT('%\"', #{skillCode}, '\"%')")
    List<User> selectTechniciansBySkill(@Param("skillCode") String skillCode);

    /**
     * 支持技能筛选的维修人员查询
     * 如果skill为空或null，返回所有维修人员
     * 否则返回具有指定技能的维修人员
     * 
     * @param skill 技能代码（可选）
     * @return 维修人员列表
     */
    @Select("<script>" +
            "SELECT * FROM user WHERE role = 'TECHNICIAN' AND status = 1 " +
            "<if test='skill != null and skill != \"\"'>" +
            "AND skills LIKE CONCAT('%\"', #{skill}, '\"%')" +
            "</if>" +
            "</script>")
    List<User> selectTechniciansBySkillFilter(@Param("skill") String skill);

    /**
     * 统计指定角色的用户数量
     * 
     * @param role 用户角色
     * @return 该角色的用户数量
     */
    @Select("SELECT COUNT(*) FROM user WHERE role = #{role}")
    long countByRole(@Param("role") Role role);
}
