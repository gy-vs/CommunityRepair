package com.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.*;
import com.repair.entity.enums.OrderStatus;
import com.repair.vo.WorkOrderVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单服务接口
 */
public interface WorkOrderService {

    /**
     * 创建工单（居民）
     */
    WorkOrderVO create(WorkOrderDTO dto);

    /**
     * 查询工单详情
     */
    WorkOrderVO getById(Long id);

    /**
     * 查询工单详情（按工单号）
     */
    WorkOrderVO getByOrderNo(String orderNo);

    /**
     * 查询当前居民的工单列表
     */
    IPage<WorkOrderVO> getMyOrders(int page, int size, OrderStatus status);

    /**
     * 查询所有工单列表（管理员）
     */
    IPage<WorkOrderVO> getAllOrders(int page, int size, OrderStatus status, 
            String faultType, LocalDateTime startTime, LocalDateTime endTime, String keyword);

    /**
     * 查询分配给当前维修人员的工单列表
     */
    IPage<WorkOrderVO> getTechnicianOrders(int page, int size, OrderStatus status);

    /**
     * 派单（管理员）
     */
    WorkOrderVO assign(Long orderId, AssignOrderDTO dto);

    /**
     * 批量派单（管理员）
     */
    List<WorkOrderVO> batchAssign(BatchAssignDTO dto);

    /**
     * 接单（维修人员）
     */
    WorkOrderVO accept(Long orderId);

    /**
     * 拒绝接单（维修人员）
     */
    WorkOrderVO reject(Long orderId, RejectOrderDTO dto);

    /**
     * 完成工单（维修人员）
     */
    WorkOrderVO complete(Long orderId, CompleteOrderDTO dto);

    /**
     * 管理员手动更新工单状态（用于特殊情况）
     */
    WorkOrderVO updateStatusByAdmin(Long orderId, String status, String remark);

    /**
     * 导出工单数据
     */
    byte[] exportOrders(OrderStatus status, String faultType, 
            LocalDateTime startTime, LocalDateTime endTime, String keyword);

    /**
     * 统计工单数量
     */
    long countByStatus(OrderStatus status);
}
