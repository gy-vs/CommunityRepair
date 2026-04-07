package com.repair.service;

import com.repair.entity.User;
import com.repair.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 技能匹配服务
 * 负责根据故障类型匹配具有相应技能的维修人员
 */
@Service
public class SkillMatcherService {

    @Autowired
    private UserMapper userMapper;

    /**
     * 故障类型到技能代码的映射
     */
    private static final Map<String, String> FAULT_TYPE_TO_SKILL_MAPPING = Map.ofEntries(
            Map.entry("水电维修", "ELECTRICAL"),
            Map.entry("门窗维修", "DOOR_WINDOW"),
            Map.entry("管道维修", "PLUMBING"),
            Map.entry("管道疏通", "PLUMBING"),
            Map.entry("电器维修", "APPLIANCE"),
            Map.entry("家电维修", "APPLIANCE"),
            Map.entry("土建维修", "CONSTRUCTION"),
            Map.entry("墙面维修", "CONSTRUCTION"),
            Map.entry("公共设施", "OTHER")
    );

    /**
     * 根据故障类型获取匹配的维修人员
     * 
     * @param faultType 故障类型（如：水电维修、门窗维修等）
     * @return 具有匹配技能的维修人员列表
     */
    public List<User> getMatchingTechnicians(String faultType) {
        String skillCode = mapFaultTypeToSkill(faultType);
        return userMapper.selectTechniciansBySkill(skillCode);
    }

    /**
     * 故障类型到技能代码的映射
     * 
     * @param faultType 故障类型
     * @return 对应的技能代码，如果没有匹配则返回"OTHER"
     */
    public String mapFaultTypeToSkill(String faultType) {
        if (faultType == null) {
            return "OTHER";
        }
        return FAULT_TYPE_TO_SKILL_MAPPING.getOrDefault(faultType, "OTHER");
    }

    /**
     * 获取所有支持的故障类型
     * 
     * @return 故障类型列表
     */
    public List<String> getSupportedFaultTypes() {
        return List.copyOf(FAULT_TYPE_TO_SKILL_MAPPING.keySet());
    }

    /**
     * 获取所有技能代码
     * 
     * @return 技能代码列表
     */
    public List<String> getAllSkillCodes() {
        return List.of("ELECTRICAL", "DOOR_WINDOW", "PLUMBING", "APPLIANCE", "CONSTRUCTION", "OTHER");
    }
}
