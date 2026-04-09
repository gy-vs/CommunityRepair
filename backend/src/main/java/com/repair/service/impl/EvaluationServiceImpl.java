package com.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.aspect.OperationLogAnnotation;
import com.repair.dto.EvaluationDTO;
import com.repair.entity.Evaluation;
import com.repair.entity.User;
import com.repair.entity.WorkOrder;
import com.repair.entity.enums.OrderStatus;
import com.repair.entity.enums.Role;
import com.repair.exception.BusinessException;
import com.repair.mapper.EvaluationMapper;
import com.repair.mapper.UserMapper;
import com.repair.mapper.WorkOrderMapper;
import com.repair.security.SecurityUtils;
import com.repair.service.EvaluationService;
import com.repair.vo.EvaluationStatisticsVO;
import com.repair.vo.EvaluationVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评价服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationMapper evaluationMapper;
    private final WorkOrderMapper workOrderMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    @OperationLogAnnotation(module = "评价管理", action = "提交评价")
    public EvaluationVO create(EvaluationDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();

        // 查询工单
        WorkOrder order = workOrderMapper.selectById(dto.getOrderId());
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        // 验证是否是自己的工单
        if (!userId.equals(order.getResidentId())) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无权评价此工单");
        }

        // 验证工单状态
        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new BusinessException(BusinessException.ORDER_NOT_COMPLETED, "工单未完成，无法评价");
        }

        // 验证是否已评价
        Long count = evaluationMapper.selectCount(
                new LambdaQueryWrapper<Evaluation>().eq(Evaluation::getOrderId, dto.getOrderId())
        );
        if (count > 0) {
            throw new BusinessException(BusinessException.DUPLICATE_EVALUATION, "该工单已评价");
        }

        // 创建评价
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(dto.getOrderId());
        evaluation.setResidentId(userId);
        evaluation.setTechnicianId(order.getTechnicianId());
        evaluation.setRating(dto.getRating());
        evaluation.setContent(dto.getContent());

        evaluationMapper.insert(evaluation);

        log.info("评价提交成功: orderId={}, rating={}", dto.getOrderId(), dto.getRating());

        return buildEvaluationVO(evaluation);
    }

    @Override
    public List<EvaluationStatisticsVO> getStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        // 获取所有维修人员
        List<User> technicians = userMapper.selectList(
                new LambdaQueryWrapper<User>().eq(User::getRole, Role.TECHNICIAN)
        );

        List<EvaluationStatisticsVO> result = new ArrayList<>();

        for (User technician : technicians) {
            EvaluationStatisticsVO vo = calculateTechnicianStatistics(
                    technician.getId(), technician.getRealName(), startTime, endTime);
            result.add(vo);
        }

        // 按平均分降序排列 - 高评分在前
        result.sort((a, b) -> {
            if (a.getAverageRating() == null && b.getAverageRating() == null) return 0;
            if (a.getAverageRating() == null) return 1;
            if (b.getAverageRating() == null) return -1;
            return Double.compare(b.getAverageRating(), a.getAverageRating());
        });

        return result;
    }

    @Override
    public IPage<EvaluationVO> getTechnicianEvaluations(Long technicianId, int page, int size) {
        // 数据权限校验：仅管理员和维修工本人可查看
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !currentUserId.equals(technicianId)) {
            throw new BusinessException(BusinessException.PERMISSION_DENIED, "无权查看此维修工的评价数据");
        }

        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getTechnicianId, technicianId)
                .orderByDesc(Evaluation::getCreatedAt);

        IPage<Evaluation> evaluationPage = evaluationMapper.selectPage(new Page<>(page, size), wrapper);

        return evaluationPage.convert(this::buildEvaluationVO);
    }

    @Override
    public EvaluationStatisticsVO getOverallStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<Evaluation>()
                .ge(startTime != null, Evaluation::getCreatedAt, startTime)
                .le(endTime != null, Evaluation::getCreatedAt, endTime);

        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);

        EvaluationStatisticsVO vo = new EvaluationStatisticsVO();
        vo.setTechnicianName("整体");
        vo.setTotalCount((long) evaluations.size());

        if (!evaluations.isEmpty()) {
            double avgRating = evaluations.stream()
                    .mapToInt(Evaluation::getRating)
                    .average()
                    .orElse(0);
            vo.setAverageRating(Math.round(avgRating * 100.0) / 100.0);

            Map<Integer, Long> ratingCounts = evaluations.stream()
                    .collect(Collectors.groupingBy(Evaluation::getRating, Collectors.counting()));

            vo.setRating5Count(ratingCounts.getOrDefault(5, 0L));
            vo.setRating4Count(ratingCounts.getOrDefault(4, 0L));
            vo.setRating3Count(ratingCounts.getOrDefault(3, 0L));
            vo.setRating2Count(ratingCounts.getOrDefault(2, 0L));
            vo.setRating1Count(ratingCounts.getOrDefault(1, 0L));
        } else {
            vo.setAverageRating(0.0);
            vo.setRating5Count(0L);
            vo.setRating4Count(0L);
            vo.setRating3Count(0L);
            vo.setRating2Count(0L);
            vo.setRating1Count(0L);
        }

        return vo;
    }

    private EvaluationStatisticsVO calculateTechnicianStatistics(Long technicianId, String technicianName,
            LocalDateTime startTime, LocalDateTime endTime) {
        
        LambdaQueryWrapper<Evaluation> wrapper = new LambdaQueryWrapper<Evaluation>()
                .eq(Evaluation::getTechnicianId, technicianId)
                .ge(startTime != null, Evaluation::getCreatedAt, startTime)
                .le(endTime != null, Evaluation::getCreatedAt, endTime);

        List<Evaluation> evaluations = evaluationMapper.selectList(wrapper);

        EvaluationStatisticsVO vo = new EvaluationStatisticsVO();
        vo.setTechnicianId(technicianId);
        vo.setTechnicianName(technicianName);
        vo.setTotalCount((long) evaluations.size());

        if (!evaluations.isEmpty()) {
            double avgRating = evaluations.stream()
                    .mapToInt(Evaluation::getRating)
                    .average()
                    .orElse(0);
            vo.setAverageRating(Math.round(avgRating * 100.0) / 100.0);

            Map<Integer, Long> ratingCounts = evaluations.stream()
                    .collect(Collectors.groupingBy(Evaluation::getRating, Collectors.counting()));

            vo.setRating5Count(ratingCounts.getOrDefault(5, 0L));
            vo.setRating4Count(ratingCounts.getOrDefault(4, 0L));
            vo.setRating3Count(ratingCounts.getOrDefault(3, 0L));
            vo.setRating2Count(ratingCounts.getOrDefault(2, 0L));
            vo.setRating1Count(ratingCounts.getOrDefault(1, 0L));
        } else {
            vo.setAverageRating(0.0);
            vo.setRating5Count(0L);
            vo.setRating4Count(0L);
            vo.setRating3Count(0L);
            vo.setRating2Count(0L);
            vo.setRating1Count(0L);
        }

        return vo;
    }

    private EvaluationVO buildEvaluationVO(Evaluation evaluation) {
        EvaluationVO vo = EvaluationVO.fromEntity(evaluation);

        // 填充居民信息
        User resident = userMapper.selectById(evaluation.getResidentId());
        if (resident != null) {
            vo.setResidentName(resident.getRealName());
        }

        // 填充维修人员信息
        User technician = userMapper.selectById(evaluation.getTechnicianId());
        if (technician != null) {
            vo.setTechnicianName(technician.getRealName());
        }

        // 填充工单号
        WorkOrder order = workOrderMapper.selectById(evaluation.getOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
        }

        return vo;
    }
}
