package com.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.repair.dto.LoginDTO;
import com.repair.dto.RegisterDTO;
import com.repair.entity.User;
import com.repair.entity.enums.Role;
import com.repair.exception.BusinessException;
import com.repair.mapper.UserMapper;
import com.repair.security.SecurityUtils;
import com.repair.service.AuthService;
import com.repair.service.VerificationCodeService;
import com.repair.util.JwtUtil;
import com.repair.vo.LoginVO;
import com.repair.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final VerificationCodeService verificationCodeService;

    private static final String REGISTER_TYPE = "REGISTER";

    @Override
    public LoginVO login(LoginDTO dto) {
        // 只通过用户名查询
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );

        if (user == null) {
            throw new BusinessException(BusinessException.AUTH_FAILED, "用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(BusinessException.AUTH_FAILED, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(BusinessException.USER_DISABLED, "账号已被禁用");
        }
        
        // 校验客户端类型与角色匹配
        String clientType = dto.getClientType();
        if ("admin".equals(clientType)) {
            // 管理端只允许管理员和维修人员登录
            if (user.getRole() == Role.RESIDENT) {
                throw new BusinessException(BusinessException.AUTH_FAILED, "居民账号请使用居民端登录");
            }
        } else if ("user".equals(clientType)) {
            // 居民端只允许居民登录
            if (user.getRole() != Role.RESIDENT) {
                throw new BusinessException(BusinessException.AUTH_FAILED, "该账号请使用管理端登录");
            }
        }

        // 生成令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());

        log.info("用户登录成功: userId={}, username={}, role={}", user.getId(), user.getUsername(), user.getRole());

        return LoginVO.of(token, UserVO.fromEntity(user));
    }

    @Override
    @Transactional
    public UserVO register(RegisterDTO dto) {
        // 验证验证码
        boolean codeValid = verificationCodeService.verifyCode(dto.getPhone(), dto.getCode(), REGISTER_TYPE);
        if (!codeValid) {
            throw new BusinessException(VerificationCodeService.CODE_INVALID_OR_EXPIRED, "验证码错误或已过期");
        }

        // 检查用户名是否已存在
        Long usernameCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername())
        );
        if (usernameCount > 0) {
            throw new BusinessException(BusinessException.USERNAME_ALREADY_EXISTS, "用户名已被注册");
        }

        // 检查手机号是否已存在
        Long phoneCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getPhone, dto.getPhone())
        );
        if (phoneCount > 0) {
            throw new BusinessException(BusinessException.PHONE_ALREADY_EXISTS, "手机号已被注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRealName(dto.getRealName());
        user.setAddress(dto.getAddress());
        user.setRole(Role.RESIDENT);
        user.setStatus(1);

        userMapper.insert(user);

        log.info("居民注册成功: userId={}, username={}", user.getId(), user.getUsername());

        return UserVO.fromEntity(user);
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(BusinessException.AUTH_FAILED, "未登录");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "用户不存在");
        }

        return UserVO.fromEntity(user);
    }
}
