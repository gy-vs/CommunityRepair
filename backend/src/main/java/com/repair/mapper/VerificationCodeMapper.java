package com.repair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.repair.entity.VerificationCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 验证码Mapper接口
 */
@Mapper
public interface VerificationCodeMapper extends BaseMapper<VerificationCode> {

    /**
     * 查找有效的验证码（未使用且未过期）
     * 
     * @param phone 手机号
     * @param type 验证码类型
     * @return 有效的验证码，如果不存在则返回null
     */
    @Select("SELECT * FROM verification_code " +
            "WHERE phone = #{phone} AND type = #{type} " +
            "AND used = 0 AND expired_at > NOW() " +
            "ORDER BY created_at DESC LIMIT 1")
    VerificationCode findValidCode(@Param("phone") String phone, @Param("type") String type);

    /**
     * 查找最近发送的验证码（用于频率限制检查）
     * 
     * @param phone 手机号
     * @param type 验证码类型
     * @return 最近发送的验证码，如果不存在则返回null
     */
    @Select("SELECT * FROM verification_code " +
            "WHERE phone = #{phone} AND type = #{type} " +
            "ORDER BY created_at DESC LIMIT 1")
    VerificationCode findLatestByPhone(@Param("phone") String phone, @Param("type") String type);
}
