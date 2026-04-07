package com.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.aspect.OperationLogAnnotation;
import com.repair.dto.CreateTechnicianDTO;
import com.repair.dto.UpdateProfileDTO;
import com.repair.entity.User;
import com.repair.entity.enums.Role;
import com.repair.exception.BusinessException;
import com.repair.mapper.UserMapper;
import com.repair.security.SecurityUtils;
import com.repair.service.UserService;
import com.repair.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public IPage<UserVO> getUsers(int page, int size, Role role, Integer status, String keyword) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(role != null, User::getRole, role)
                .eq(status != null, User::getStatus, status)
                .orderByDesc(User::getCreatedAt);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or()
                    .like(User::getRealName, keyword)
                    .or()
                    .like(User::getPhone, keyword)
            );
        }

        IPage<User> userPage = userMapper.selectPage(new Page<>(page, size), wrapper);

        return userPage.convert(UserVO::fromEntity);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "用户管理", action = "创建维修人员")
    public UserVO createTechnician(CreateTechnicianDTO dto) {
        // 检查用户名是否已存在
        Long usernameCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (usernameCount > 0) {
            throw new BusinessException(BusinessException.USERNAME_ALREADY_EXISTS, "用户名已存在");
        }

        // 检查手机号是否已存在
        Long phoneCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, dto.getPhone())
        );
        if (phoneCount > 0) {
            throw new BusinessException(BusinessException.PHONE_ALREADY_EXISTS, "手机号已被使用");
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRealName(dto.getRealName());
        user.setRole(Role.TECHNICIAN);
        user.setStatus(1);
        
        // 设置技能
        if (dto.getSkills() != null && !dto.getSkills().isEmpty()) {
            user.setSkillList(dto.getSkills());
        }

        userMapper.insert(user);

        log.info("维修人员创建成功: userId={}, username={}", user.getId(), user.getUsername());

        return UserVO.fromEntity(user);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "用户管理", action = "更新用户状态")
    public UserVO updateStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "用户不存在");
        }

        user.setStatus(status);
        userMapper.updateById(user);

        log.info("用户状态更新: userId={}, status={}", userId, status);

        return UserVO.fromEntity(user);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "用户管理", action = "更新维修人员技能")
    public UserVO updateSkills(Long userId, List<String> skills) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "用户不存在");
        }

        if (user.getRole() != Role.TECHNICIAN) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "只能为维修人员设置技能");
        }

        user.setSkillList(skills);
        userMapper.updateById(user);

        log.info("维修人员技能更新: userId={}, skills={}", userId, skills);

        return UserVO.fromEntity(user);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "用户管理", action = "更新个人信息")
    public UserVO updateProfile(UpdateProfileDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "用户不存在");
        }

        // 检查手机号是否被其他用户使用
        if (StringUtils.hasText(dto.getPhone()) && !dto.getPhone().equals(user.getPhone())) {
            Long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getPhone, dto.getPhone())
                            .ne(User::getId, userId)
            );
            if (count > 0) {
                throw new BusinessException(BusinessException.PHONE_ALREADY_EXISTS, "手机号已被使用");
            }
            user.setPhone(dto.getPhone());
        }

        if (StringUtils.hasText(dto.getRealName())) {
            user.setRealName(dto.getRealName());
        }

        if (StringUtils.hasText(dto.getAddress())) {
            user.setAddress(dto.getAddress());
        }

        userMapper.updateById(user);

        log.info("个人信息更新: userId={}", userId);

        return UserVO.fromEntity(user);
    }

    @Override
    public List<UserVO> getTechnicians() {
        List<User> technicians = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getRole, Role.TECHNICIAN)
                        .eq(User::getStatus, 1)
                        .orderByAsc(User::getRealName)
        );

        return technicians.stream()
                .map(UserVO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserVO> getTechnicians(String skill) {
        List<User> technicians = userMapper.selectTechniciansBySkillFilter(skill);
        return technicians.stream()
                .map(UserVO::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public User getByPhone(String phone) {
        return userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getPhone, phone)
        );
    }

    @Override
    @Transactional
    public void updatePassword(String phone, String newPassword) {
        User user = getByPhone(phone);
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        log.info("用户密码已重置: phone={}", phone);
    }
}
