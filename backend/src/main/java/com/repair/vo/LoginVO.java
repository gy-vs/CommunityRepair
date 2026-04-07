package com.repair.vo;

import lombok.Data;

/**
 * 登录响应视图对象
 */
@Data
public class LoginVO {

    private String token;
    private UserVO user;

    public static LoginVO of(String token, UserVO user) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(user);
        return vo;
    }
}
