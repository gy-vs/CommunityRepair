package com.repair.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.entity.OperationLog;
import com.repair.entity.User;
import com.repair.mapper.OperationLogMapper;
import com.repair.mapper.UserMapper;
import com.repair.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final OperationLogMapper operationLogMapper;
    private final UserMapper userMapper;

    /**
     * 获取操作日志列表（管理员）
     */
    @GetMapping
    public Result<IPage<Map<String, Object>>> getLogs(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {

        LocalDateTime startTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;

        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .eq(StringUtils.hasText(module), OperationLog::getModule, module)
                .eq(StringUtils.hasText(action), OperationLog::getAction, action)
                .ge(startTime != null, OperationLog::getCreatedAt, startTime)
                .le(endTime != null, OperationLog::getCreatedAt, endTime)
                .orderByDesc(OperationLog::getCreatedAt);

        IPage<OperationLog> logPage = operationLogMapper.selectPage(new Page<>(current, size), wrapper);

        // 转换为包含用户名的Map
        IPage<Map<String, Object>> resultPage = logPage.convert(log -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", log.getId());
            map.put("userId", log.getUserId());
            map.put("module", log.getModule());
            map.put("action", log.getAction());
            map.put("params", log.getParams());
            map.put("result", log.getResult());
            map.put("ip", log.getIp());
            map.put("createdAt", log.getCreatedAt());

            if (log.getUserId() != null) {
                User user = userMapper.selectById(log.getUserId());
                map.put("userName", user != null ? user.getRealName() : "未知");
            } else {
                map.put("userName", "系统");
            }

            return map;
        });

        return Result.success(resultPage);
    }

    /**
     * 获取日志模块列表
     */
    @GetMapping("/modules")
    public Result<List<String>> getModules() {
        List<OperationLog> logs = operationLogMapper.selectList(
                new LambdaQueryWrapper<OperationLog>()
                        .select(OperationLog::getModule)
                        .groupBy(OperationLog::getModule)
        );
        List<String> modules = logs.stream()
                .map(OperationLog::getModule)
                .distinct()
                .collect(Collectors.toList());
        return Result.success(modules);
    }
}
