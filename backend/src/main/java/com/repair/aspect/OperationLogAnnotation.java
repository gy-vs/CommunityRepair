package com.repair.aspect;

import java.lang.annotation.*;

/**
 * 操作日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLogAnnotation {

    /**
     * 模块名称
     */
    String module();

    /**
     * 操作类型
     */
    String action();
}
