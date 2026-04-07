package com.repair.entity.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

/**
 * 图片类型枚举
 */
@Getter
public enum ImageType {
    FAULT("FAULT", "故障图片"),
    COMPLETION("COMPLETION", "完成图片");

    @EnumValue
    @JsonValue
    private final String code;
    private final String description;

    ImageType(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public static ImageType fromCode(String code) {
        for (ImageType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown image type code: " + code);
    }
}
