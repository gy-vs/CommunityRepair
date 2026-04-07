package com.repair.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.repair.entity.OperationLog;
import com.repair.mapper.OperationLogMapper;
import com.repair.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 操作日志AOP切面
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final ObjectMapper objectMapper;

    @Around("@annotation(operationLogAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLogAnnotation operationLogAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        String resultStr = "success";

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable e) {
            resultStr = "fail: " + e.getMessage();
            throw e;
        } finally {
            try {
                saveOperationLog(joinPoint, operationLogAnnotation, resultStr, System.currentTimeMillis() - startTime);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private void saveOperationLog(ProceedingJoinPoint joinPoint, OperationLogAnnotation annotation, String result, long costTime) {
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(SecurityUtils.getCurrentUserId());
        operationLog.setModule(annotation.module());
        operationLog.setAction(annotation.action());
        operationLog.setResult(result + " (" + costTime + "ms)");
        operationLog.setIp(getClientIp());

        // 获取请求参数
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = joinPoint.getArgs();
            
            if (paramNames != null && args != null && paramNames.length > 0) {
                StringBuilder params = new StringBuilder();
                for (int i = 0; i < paramNames.length; i++) {
                    if (args[i] != null && !isFilteredParam(paramNames[i])) {
                        if (params.length() > 0) {
                            params.append(", ");
                        }
                        params.append(paramNames[i]).append("=");
                        try {
                            String argStr = objectMapper.writeValueAsString(args[i]);
                            // 限制参数长度
                            if (argStr.length() > 500) {
                                argStr = argStr.substring(0, 500) + "...";
                            }
                            params.append(argStr);
                        } catch (Exception e) {
                            params.append(args[i].toString());
                        }
                    }
                }
                operationLog.setParams(params.toString());
            }
        } catch (Exception e) {
            log.warn("获取请求参数失败", e);
        }

        operationLogMapper.insert(operationLog);
        log.info("操作日志: module={}, action={}, userId={}, result={}", 
                annotation.module(), annotation.action(), operationLog.getUserId(), result);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = request.getHeader("X-Forwarded-For");
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getHeader("X-Real-IP");
                }
                if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                    ip = request.getRemoteAddr();
                }
                // 多个代理时取第一个IP
                if (ip != null && ip.contains(",")) {
                    ip = ip.split(",")[0].trim();
                }
                return ip;
            }
        } catch (Exception e) {
            log.warn("获取客户端IP失败", e);
        }
        return "unknown";
    }

    private boolean isFilteredParam(String paramName) {
        // 过滤敏感参数
        return "password".equalsIgnoreCase(paramName) || 
               "token".equalsIgnoreCase(paramName) ||
               "file".equalsIgnoreCase(paramName);
    }
}
