package com.repair.vo;

import com.repair.entity.Evaluation;
import com.repair.entity.OrderImage;
import com.repair.entity.WorkOrder;
import com.repair.entity.enums.OrderStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单视图对象
 */
@Data
public class WorkOrderVO {

    private Long id;
    private String orderNo;
    private Long residentId;
    private Long technicianId;
    private Long adminId;
    private String faultType;
    private String description;
    private OrderStatus status;
    private String rejectReason;
    private LocalDateTime assignedAt;
    private LocalDateTime acceptedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 关联信息
    private String residentName;
    private String residentPhone;
    private String residentAddress;
    private String technicianName;
    private String technicianPhone;
    private String adminName;

    // 图片列表
    private List<OrderImage> images;

    // 评价信息
    private EvaluationVO evaluation;

    public static WorkOrderVO fromEntity(WorkOrder order) {
        if (order == null) {
            return null;
        }
        WorkOrderVO vo = new WorkOrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setResidentId(order.getResidentId());
        vo.setTechnicianId(order.getTechnicianId());
        vo.setAdminId(order.getAdminId());
        vo.setFaultType(order.getFaultType());
        vo.setDescription(order.getDescription());
        vo.setStatus(order.getStatus());
        vo.setRejectReason(order.getRejectReason());
        vo.setAssignedAt(order.getAssignedAt());
        vo.setAcceptedAt(order.getAcceptedAt());
        vo.setCompletedAt(order.getCompletedAt());
        vo.setCreatedAt(order.getCreatedAt());
        vo.setUpdatedAt(order.getUpdatedAt());
        return vo;
    }
}
