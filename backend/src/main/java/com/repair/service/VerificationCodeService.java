package com.repair.service;

import com.repair.entity.VerificationCode;
import com.repair.exception.BusinessException;
import com.repair.mapper.VerificationCodeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 验证码服务
 * 提供验证码生成、发送和验证功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationCodeService {

    /**
     * 是否启用模拟短信模式
     * 生产环境应设为false并对接真实短信服务商
     */
    @Value("${sms.mock.enabled:true}")
    private boolean smsMockEnabled;

    /**
     * 验证码长度
     */
    private static final int CODE_LENGTH = 6;

    /**
     * 验证码有效期（分钟）
     */
    private static final int EXPIRE_MINUTES = 5;

    /**
     * 发送间隔（秒）
     */
    private static final int SEND_INTERVAL_SECONDS = 60;

    /**
     * 验证码发送频率限制错误码
     */
    public static final int CODE_SEND_TOO_FREQUENT = 6001;

    /**
     * 验证码错误或过期错误码
     */
    public static final int CODE_INVALID_OR_EXPIRED = 6002;

    private final VerificationCodeMapper codeMapper;

    /**
     * 生成并发送验证码
     *
     * @param phone 手机号
     * @param type  验证码类型（如：PASSWORD_RESET）
     * @throws BusinessException 如果发送频率过快
     */
    @Transactional
    public void sendCode(String phone, String type) {
        // 检查发送频率
        if (!canSendCode(phone, type)) {
            throw new BusinessException(CODE_SEND_TOO_FREQUENT, "请60秒后再试");
        }

        // 生成随机验证码
        String code = generateCode();

        // 保存验证码
        VerificationCode entity = new VerificationCode();
        entity.setPhone(phone);
        entity.setCode(code);
        entity.setType(type);
        entity.setExpiredAt(LocalDateTime.now().plusMinutes(EXPIRE_MINUTES));
        entity.setUsed(0);
        entity.setCreatedAt(LocalDateTime.now());
        codeMapper.insert(entity);

        // 发送短信
        sendSms(phone, code);

        log.info("验证码已发送: phone={}, type={}", phone, type);
    }

    /**
     * 验证验证码
     *
     * @param phone 手机号
     * @param code  验证码
     * @param type  验证码类型
     * @return 验证是否成功
     */
    @Transactional
    public boolean verifyCode(String phone, String code, String type) {
        // 查找有效的验证码
        VerificationCode entity = codeMapper.findValidCode(phone, type);

        if (entity == null) {
            log.debug("未找到有效验证码: phone={}, type={}", phone, type);
            return false;
        }

        // 验证码不匹配
        if (!entity.getCode().equals(code)) {
            log.debug("验证码不匹配: phone={}, type={}", phone, type);
            return false;
        }

        // 检查是否过期（双重检查，虽然SQL已经过滤）
        if (entity.getExpiredAt().isBefore(LocalDateTime.now())) {
            log.debug("验证码已过期: phone={}, type={}", phone, type);
            return false;
        }

        // 标记为已使用
        entity.setUsed(1);
        codeMapper.updateById(entity);

        log.info("验证码验证成功: phone={}, type={}", phone, type);
        return true;
    }

    /**
     * 检查是否可以发送验证码（频率限制）
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @return 是否可以发送
     */
    public boolean canSendCode(String phone, String type) {
        VerificationCode latest = codeMapper.findLatestByPhone(phone, type);

        if (latest == null) {
            return true;
        }

        // 检查距离上次发送是否超过60秒
        long secondsSinceLastSend = ChronoUnit.SECONDS.between(
                latest.getCreatedAt(), LocalDateTime.now());

        return secondsSinceLastSend >= SEND_INTERVAL_SECONDS;
    }

    /**
     * 获取距离下次可发送的剩余秒数
     *
     * @param phone 手机号
     * @param type  验证码类型
     * @return 剩余秒数，如果可以立即发送则返回0
     */
    public long getRemainingSeconds(String phone, String type) {
        VerificationCode latest = codeMapper.findLatestByPhone(phone, type);

        if (latest == null) {
            return 0;
        }

        long secondsSinceLastSend = ChronoUnit.SECONDS.between(
                latest.getCreatedAt(), LocalDateTime.now());

        long remaining = SEND_INTERVAL_SECONDS - secondsSinceLastSend;
        return Math.max(0, remaining);
    }

    /**
     * 生成6位数字验证码
     * MOCK 模式下返回固定验证码 123456，便于测试
     *
     * @return 6位数字验证码
     */
    private String generateCode() {
        if (smsMockEnabled) {
            return "123456";
        }
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 发送短信
     * 根据配置决定是模拟发送还是调用真实短信服务
     *
     * @param phone 手机号
     * @param code  验证码
     */
    private void sendSms(String phone, String code) {
        if (smsMockEnabled) {
            // 模拟模式：仅在后端日志中记录验证码（不返回给前端）
            log.info("【模拟短信】手机号: {}, 验证码: {}, 有效期: {}分钟", phone, code, EXPIRE_MINUTES);
        } else {
            // 生产模式：调用真实短信服务商API
            // TODO: 对接阿里云短信、腾讯云短信等服务商
            log.info("【短信发送】向 {} 发送验证码，有效期 {} 分钟", phone, EXPIRE_MINUTES);
            throw new BusinessException(5000, "短信服务未配置，请联系管理员");
        }
    }
}
