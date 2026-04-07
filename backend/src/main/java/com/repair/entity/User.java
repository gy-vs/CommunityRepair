package com.repair.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.repair.entity.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 用户实体类
 */
@Data
@TableName("user")
public class User {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名/账号
     */
    private String username;

    /**
     * 密码（加密存储）
     */
    private String password;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 住址
     */
    private String address;

    /**
     * 技能列表（JSON数组格式）
     * 仅维修人员角色使用
     */
    private String skills;

    /**
     * 角色
     */
    private Role role;

    /**
     * 状态: 0-禁用, 1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 获取技能列表
     * 将JSON数组格式的skills字段解析为List<String>
     * @return 技能列表，如果skills为空则返回空列表
     */
    public List<String> getSkillList() {
        if (skills == null || skills.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(skills, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            return Collections.emptyList();
        }
    }

    /**
     * 设置技能列表
     * 将List<String>序列化为JSON数组格式存储
     * @param skillList 技能列表
     */
    public void setSkillList(List<String> skillList) {
        if (skillList == null || skillList.isEmpty()) {
            this.skills = null;
            return;
        }
        try {
            this.skills = objectMapper.writeValueAsString(skillList);
        } catch (JsonProcessingException e) {
            this.skills = null;
        }
    }
}
