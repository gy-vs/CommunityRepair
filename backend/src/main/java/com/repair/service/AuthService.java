package com.repair.service;

import com.repair.dto.LoginDTO;
import com.repair.dto.RegisterDTO;
import com.repair.vo.LoginVO;
import com.repair.vo.UserVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 居民注册
     */
    UserVO register(RegisterDTO dto);

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser();
}
