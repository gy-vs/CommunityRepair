package com.repair.exception;

import lombok.Getter;

/**
 * 业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;

    // 认证相关错误码
    public static final int AUTH_FAILED = 1001;
    public static final int USER_NOT_FOUND = 1002;
    public static final int USER_DISABLED = 1003;
    public static final int PHONE_ALREADY_EXISTS = 1004;
    public static final int USERNAME_ALREADY_EXISTS = 1005;

    // 工单相关错误码
    public static final int ORDER_NOT_FOUND = 2001;
    public static final int INVALID_STATUS_TRANSITION = 2002;
    public static final int ORDER_NOT_ASSIGNED = 2003;
    public static final int ORDER_NOT_COMPLETED = 2004;
    public static final int REJECT_REASON_REQUIRED = 2005;
    public static final int COMPLETION_IMAGE_REQUIRED = 2006;

    // 评价相关错误码
    public static final int DUPLICATE_EVALUATION = 3001;
    public static final int EVALUATION_NOT_ALLOWED = 3002;

    // 文件相关错误码
    public static final int FILE_UPLOAD_FAILED = 4001;
    public static final int FILE_NOT_FOUND = 4002;
    public static final int FILE_TYPE_NOT_SUPPORTED = 4003;
    public static final int FILE_SIZE_EXCEEDED = 4004;

    // 通用错误码
    public static final int PARAM_ERROR = 5001;
    public static final int PERMISSION_DENIED = 5002;
    public static final int OPERATION_FAILED = 5003;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }
}
