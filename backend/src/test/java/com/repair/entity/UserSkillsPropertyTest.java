package com.repair.entity;

import net.jqwik.api.*;
import net.jqwik.api.constraints.Size;

import java.util.*;
import java.util.stream.Collectors;

/**
 * User技能字段序列化属性测试
 * 
 * **Validates: Requirements 2.1**
 * THE System SHALL 为User实体添加skills字段，存储维修人员的技能列表
 */
class UserSkillsPropertyTest {

    /**
     * 预定义的技能类型
     */
    private static final List<String> SKILL_TYPES = List.of(
            "ELECTRICAL",    // 水电维修
            "DOOR_WINDOW",   // 门窗维修
            "PLUMBING",      // 管道维修
            "APPLIANCE",     // 电器维修
            "CONSTRUCTION",  // 土建维修
            "OTHER"          // 其他
    );

    /**
     * Property 1: 技能字段序列化往返一致性
     * 
     * **Validates: Requirements 2.1**
     * 
     * For any 有效的技能列表，将其序列化为JSON字符串后再反序列化，
     * 应得到与原始列表相同的技能集合。
     */
    @Property(tries = 100)
    void skillSerializationRoundTrip(@ForAll("validSkillLists") List<String> originalSkills) {
        User user = new User();
        
        // 序列化：设置技能列表
        user.setSkillList(originalSkills);
        
        // 反序列化：获取技能列表
        List<String> retrievedSkills = user.getSkillList();
        
        // 验证：返回的列表与原始列表一致
        // 使用Set比较，因为顺序可能不同但内容应相同
        Set<String> originalSet = new HashSet<>(originalSkills);
        Set<String> retrievedSet = new HashSet<>(retrievedSkills);
        
        assert originalSet.equals(retrievedSet) : 
            String.format("技能列表不一致: 原始=%s, 获取=%s", originalSkills, retrievedSkills);
    }

    /**
     * 边界情况：空列表
     * 
     * **Validates: Requirements 2.1**
     */
    @Property
    void emptySkillListRoundTrip() {
        User user = new User();
        List<String> emptyList = Collections.emptyList();
        
        user.setSkillList(emptyList);
        List<String> retrieved = user.getSkillList();
        
        assert retrieved.isEmpty() : "空列表应返回空列表";
    }

    /**
     * 边界情况：null值
     * 
     * **Validates: Requirements 2.1**
     */
    @Property
    void nullSkillListRoundTrip() {
        User user = new User();
        
        user.setSkillList(null);
        List<String> retrieved = user.getSkillList();
        
        assert retrieved.isEmpty() : "null应返回空列表";
    }

    /**
     * 边界情况：单个技能
     * 
     * **Validates: Requirements 2.1**
     */
    @Property(tries = 100)
    void singleSkillRoundTrip(@ForAll("singleSkill") String skill) {
        User user = new User();
        List<String> singleSkillList = List.of(skill);
        
        user.setSkillList(singleSkillList);
        List<String> retrieved = user.getSkillList();
        
        assert retrieved.size() == 1 : "单个技能列表大小应为1";
        assert retrieved.contains(skill) : "应包含原始技能";
    }

    /**
     * 边界情况：所有技能类型
     * 
     * **Validates: Requirements 2.1**
     */
    @Property
    void allSkillTypesRoundTrip() {
        User user = new User();
        List<String> allSkills = new ArrayList<>(SKILL_TYPES);
        
        user.setSkillList(allSkills);
        List<String> retrieved = user.getSkillList();
        
        Set<String> originalSet = new HashSet<>(allSkills);
        Set<String> retrievedSet = new HashSet<>(retrieved);
        
        assert originalSet.equals(retrievedSet) : "所有技能类型应完整保留";
    }

    /**
     * 验证序列化后的JSON格式正确
     * 
     * **Validates: Requirements 2.1**
     */
    @Property(tries = 100)
    void skillsFieldIsValidJson(@ForAll("validSkillLists") List<String> skills) {
        User user = new User();
        user.setSkillList(skills);
        
        String jsonSkills = user.getSkills();
        
        if (skills == null || skills.isEmpty()) {
            assert jsonSkills == null : "空列表应存储为null";
        } else {
            assert jsonSkills != null : "非空列表应有JSON值";
            assert jsonSkills.startsWith("[") && jsonSkills.endsWith("]") : 
                "JSON应为数组格式";
        }
    }

    /**
     * 生成有效的技能列表（从预定义技能类型中随机选择）
     */
    @Provide
    Arbitrary<List<String>> validSkillLists() {
        return Arbitraries.of(SKILL_TYPES)
                .list()
                .ofMinSize(0)
                .ofMaxSize(SKILL_TYPES.size())
                .map(list -> list.stream().distinct().collect(Collectors.toList()));
    }

    /**
     * 生成单个技能
     */
    @Provide
    Arbitrary<String> singleSkill() {
        return Arbitraries.of(SKILL_TYPES);
    }
}
