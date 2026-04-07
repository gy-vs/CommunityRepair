package com.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.EvaluationDTO;
import com.repair.vo.EvaluationStatisticsVO;
import com.repair.vo.EvaluationVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评价服务接口
 */
public interface EvaluationService {

    /**
     * 提交评价（居民）
     */
    EvaluationVO create(EvaluationDTO dto);

    /**
     * 获取评价统计（管理员）
     */
    List<EvaluationStatisticsVO> getStatistics(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取维修人员的评价列表
     */
    IPage<EvaluationVO> getTechnicianEvaluations(Long technicianId, int page, int size);

    /**
     * 获取整体满意度统计
     */
    EvaluationStatisticsVO getOverallStatistics(LocalDateTime startTime, LocalDateTime endTime);
}
