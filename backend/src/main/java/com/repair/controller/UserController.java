package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.CreateTechnicianDTO;
import com.repair.dto.UpdateProfileDTO;
import com.repair.entity.User;
import com.repair.entity.enums.Role;
import com.repair.service.SkillMatcherService;
import com.repair.service.UserService;
import com.repair.vo.Result;
import com.repair.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final SkillMatcherService skillMatcherService;

    /**
     * 获取用户列表（管理员）
     */
    @GetMapping
    public Result<IPage<UserVO>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUsers(page, size, role, status, keyword));
    }

    /**
     * 创建维修人员账号（管理员）
     */
    @PostMapping("/technician")
    public Result<UserVO> createTechnician(@Valid @RequestBody CreateTechnicianDTO dto) {
        return Result.success(userService.createTechnician(dto));
    }

    /**
     * 更新用户状态（管理员）
     */
    @PutMapping("/{id}/status")
    public Result<UserVO> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, Integer> body) {
        Integer status = body.get("status");
        return Result.success(userService.updateStatus(id, status));
    }

    /**
     * 更新维修人员技能（管理员）
     */
    @PutMapping("/{id}/skills")
    public Result<UserVO> updateSkills(@PathVariable Long id, @RequestBody List<String> skills) {
        return Result.success(userService.updateSkills(id, skills));
    }

    /**
     * 更新个人信息
     */
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@Valid @RequestBody UpdateProfileDTO dto) {
        return Result.success(userService.updateProfile(dto));
    }

    /**
     * 获取所有维修人员列表（支持技能筛选）
     * @param skill 技能代码（可选），如果为空则返回所有维修人员
     * @return 维修人员列表
     */
    @GetMapping("/technicians")
    public Result<List<UserVO>> getTechnicians(
            @RequestParam(required = false) String skill) {
        return Result.success(userService.getTechnicians(skill));
    }

    /**
     * 根据工单故障类型推荐维修人员
     * @param faultType 故障类型（如：水电维修、门窗维修等）
     * @return 具有匹配技能的维修人员列表
     */
    @GetMapping("/technicians/recommend")
    public Result<List<UserVO>> recommendTechnicians(
            @RequestParam String faultType) {
        List<User> technicians = skillMatcherService.getMatchingTechnicians(faultType);
        List<UserVO> voList = technicians.stream()
                .map(UserVO::fromEntity)
                .collect(Collectors.toList());
        return Result.success(voList);
    }
}
