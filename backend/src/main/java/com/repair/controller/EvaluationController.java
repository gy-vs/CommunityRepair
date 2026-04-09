package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.EvaluationDTO;
import com.repair.exception.BusinessException;
import com.repair.security.SecurityUtils;
import com.repair.service.EvaluationService;
import com.repair.vo.EvaluationStatisticsVO;
import com.repair.vo.EvaluationVO;
import com.repair.vo.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评价控制器
 */
@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final EvaluationService evaluationService;

    /**
     * 提交评价（居民）
     */
    @PostMapping
    public Result<EvaluationVO> create(@Valid @RequestBody EvaluationDTO dto) {
        return Result.success(evaluationService.create(dto));
    }

    /**
     * 获取评价统计（管理员）
     */
    @GetMapping("/statistics")
    public Result<List<EvaluationStatisticsVO>> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        LocalDateTime startTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        return Result.success(evaluationService.getStatistics(startTime, endTime));
    }

    /**
     * 获取整体满意度统计
     */
    @GetMapping("/overall")
    public Result<Map<String, Object>> getOverallStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        LocalDateTime startTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        EvaluationStatisticsVO stats = evaluationService.getOverallStatistics(startTime, endTime);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", stats.getTotalCount());
        result.put("averageRating", stats.getAverageRating());
        
        Map<Integer, Long> distribution = new HashMap<>();
        distribution.put(1, stats.getRating1Count());
        distribution.put(2, stats.getRating2Count());
        distribution.put(3, stats.getRating3Count());
        distribution.put(4, stats.getRating4Count());
        distribution.put(5, stats.getRating5Count());
        result.put("ratingDistribution", distribution);
        
        return Result.success(result);
    }

    /**
     * 获取维修人员的评价列表 - 仅管理员和维修工本人可查看
     */
    @GetMapping("/technician/{id}")
    public Result<IPage<EvaluationVO>> getTechnicianEvaluations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size) {
        // 数据权限校验：仅管理员和维修工本人可查看
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean isAdmin = SecurityUtils.isAdmin();
        
        if (!isAdmin && !currentUserId.equals(id)) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无权查看该维修人员的评价信息");
        }
        
        return Result.success(evaluationService.getTechnicianEvaluations(id, current, size));
    }
}
