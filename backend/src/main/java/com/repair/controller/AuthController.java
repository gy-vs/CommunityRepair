package com.repair.controller;

import com.repair.dto.LoginDTO;
import com.repair.dto.RegisterDTO;
import com.repair.dto.ResetPasswordRequest;
import com.repair.dto.SendCodeRequest;
import com.repair.dto.VerifyCodeRequest;
import com.repair.entity.User;
import com.repair.exception.BusinessException;
import com.repair.service.AuthService;
import com.repair.service.UserService;
import com.repair.service.VerificationCodeService;
import com.repair.vo.LoginVO;
import com.repair.vo.Result;
import com.repair.vo.UserVO;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final VerificationCodeService verificationCodeService;

    /**
     * 密码重置验证码类型
     */
    private static final String PASSWORD_RESET_TYPE = "PASSWORD_RESET";

    /**
     * 重置令牌有效期（毫秒）- 15分钟
     */
    private static final long RESET_TOKEN_EXPIRATION = 15 * 60 * 1000;

    @Value("${jwt.secret:default-secret-key-for-development-only-change-in-production}")
    private String jwtSecret;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    /**
     * 居民注册
     */
    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current-user")
    public Result<UserVO> getCurrentUser() {
        return Result.success(authService.getCurrentUser());
    }

    /**
     * 发送密码重置验证码
     */
    @PostMapping("/password/send-code")
    public Result<Void> sendResetCode(@RequestBody @Valid SendCodeRequest request) {
        // 验证手机号是否存在
        User user = userService.getByPhone(request.getPhone());
        if (user == null) {
            throw new BusinessException(BusinessException.USER_NOT_FOUND, "该手机号未注册");
        }
        verificationCodeService.sendCode(request.getPhone(), PASSWORD_RESET_TYPE);
        return Result.success();
    }

    /**
     * 发送验证码（通用接口，支持注册和密码重置）
     */
    @PostMapping("/send-code")
    public Result<Void> sendCode(@RequestBody @Valid SendCodeRequest request) {
        String type = request.getType() != null ? request.getType() : PASSWORD_RESET_TYPE;
        
        if ("REGISTER".equals(type)) {
            // 注册时检查手机号是否已被注册
            User existingUser = userService.getByPhone(request.getPhone());
            if (existingUser != null) {
                throw new BusinessException(BusinessException.PHONE_ALREADY_EXISTS, "该手机号已被注册");
            }
        } else if (PASSWORD_RESET_TYPE.equals(type)) {
            // 密码重置时检查手机号是否存在
            User user = userService.getByPhone(request.getPhone());
            if (user == null) {
                throw new BusinessException(BusinessException.USER_NOT_FOUND, "该手机号未注册");
            }
        }
        
        verificationCodeService.sendCode(request.getPhone(), type);
        return Result.success();
    }

    /**
     * 验证验证码
     */
    @PostMapping("/password/verify-code")
    public Result<String> verifyResetCode(@RequestBody @Valid VerifyCodeRequest request) {
        boolean valid = verificationCodeService.verifyCode(
                request.getPhone(), request.getCode(), PASSWORD_RESET_TYPE);
        if (!valid) {
            throw new BusinessException(VerificationCodeService.CODE_INVALID_OR_EXPIRED, "验证码错误或已过期");
        }
        // 返回重置令牌
        String resetToken = generateResetToken(request.getPhone());
        return Result.success(resetToken);
    }

    /**
     * 重置密码
     */
    @PostMapping("/password/reset")
    public Result<Void> resetPassword(@RequestBody @Valid ResetPasswordRequest request) {
        // 验证重置令牌
        String phone = validateResetToken(request.getResetToken());
        if (phone == null) {
            throw new BusinessException(BusinessException.AUTH_FAILED, "重置链接已失效");
        }
        // 更新密码
        userService.updatePassword(phone, request.getNewPassword());
        return Result.success();
    }

    /**
     * 生成密码重置令牌
     * 使用JWT格式，包含手机号和过期时间
     *
     * @param phone 手机号
     * @return 重置令牌
     */
    private String generateResetToken(String phone) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiration = new Date(now.getTime() + RESET_TOKEN_EXPIRATION);

        return Jwts.builder()
                .subject(phone)
                .claim("type", "password_reset")
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();
    }

    /**
     * 验证密码重置令牌
     *
     * @param resetToken 重置令牌
     * @return 手机号，如果令牌无效或过期返回null
     */
    private String validateResetToken(String resetToken) {
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            var claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(resetToken)
                    .getPayload();

            // 验证令牌类型
            String type = claims.get("type", String.class);
            if (!"password_reset".equals(type)) {
                log.warn("无效的重置令牌类型: {}", type);
                return null;
            }

            return claims.getSubject();
        } catch (Exception e) {
            log.warn("重置令牌验证失败: {}", e.getMessage());
            return null;
        }
    }
}
