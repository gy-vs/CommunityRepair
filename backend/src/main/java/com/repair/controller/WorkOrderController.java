package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.*;
import com.repair.entity.enums.OrderStatus;
import com.repair.service.WorkOrderService;
import com.repair.vo.Result;
import com.repair.vo.WorkOrderVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 工单控制器
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    /**
     * 创建工单（居民）
     */
    @PostMapping
    public Result<WorkOrderVO> create(@Valid @RequestBody WorkOrderDTO dto) {
        return Result.success(workOrderService.create(dto));
    }

    /**
     * 查询工单详情
     */
    @GetMapping("/{id}")
    public Result<WorkOrderVO> getById(@PathVariable Long id) {
        return Result.success(workOrderService.getById(id));
    }

    /**
     * 按工单号查询
     */
    @GetMapping("/no/{orderNo}")
    public Result<WorkOrderVO> getByOrderNo(@PathVariable String orderNo) {
        return Result.success(workOrderService.getByOrderNo(orderNo));
    }

    /**
     * 查询当前居民的工单列表
     */
    @GetMapping("/my")
    public Result<IPage<WorkOrderVO>> getMyOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) OrderStatus status) {
        return Result.success(workOrderService.getMyOrders(current, size, status));
    }

    /**
     * 查询所有工单列表（管理员）
     */
    @GetMapping
    public Result<IPage<WorkOrderVO>> getAllOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String faultType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String keyword) {
        LocalDateTime startTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        return Result.success(workOrderService.getAllOrders(current, size, status, faultType, startTime, endTime, keyword));
    }

    /**
     * 查询分配给当前维修人员的工单列表
     */
    @GetMapping("/technician")
    public Result<IPage<WorkOrderVO>> getTechnicianOrders(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) OrderStatus status) {
        return Result.success(workOrderService.getTechnicianOrders(current, size, status));
    }

    /**
     * 获取工单统计（管理员）
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", workOrderService.countByStatus(null));
        stats.put("pendingOrders", workOrderService.countByStatus(OrderStatus.PENDING));
        stats.put("assignedOrders", workOrderService.countByStatus(OrderStatus.ASSIGNED));
        stats.put("inProgressOrders", workOrderService.countByStatus(OrderStatus.IN_PROGRESS));
        stats.put("completedOrders", workOrderService.countByStatus(OrderStatus.COMPLETED));
        return Result.success(stats);
    }

    /**
     * 派单（管理员）
     */
    @PutMapping("/{id}/assign")
    public Result<WorkOrderVO> assign(@PathVariable Long id, @Valid @RequestBody AssignOrderDTO dto) {
        return Result.success(workOrderService.assign(id, dto));
    }

    /**
     * 批量派单（管理员）
     */
    @PutMapping("/batch-assign")
    public Result<List<WorkOrderVO>> batchAssign(@Valid @RequestBody BatchAssignDTO dto) {
        return Result.success(workOrderService.batchAssign(dto));
    }

    /**
     * 接单（维修人员）
     */
    @PutMapping("/{id}/accept")
    public Result<WorkOrderVO> accept(@PathVariable Long id) {
        return Result.success(workOrderService.accept(id));
    }

    /**
     * 拒绝接单（维修人员）
     */
    @PutMapping("/{id}/reject")
    public Result<WorkOrderVO> reject(@PathVariable Long id, @Valid @RequestBody RejectOrderDTO dto) {
        return Result.success(workOrderService.reject(id, dto));
    }

    /**
     * 完成工单（维修人员）
     */
    @PutMapping("/{id}/complete")
    public Result<WorkOrderVO> complete(@PathVariable Long id, @Valid @RequestBody CompleteOrderDTO dto) {
        return Result.success(workOrderService.complete(id, dto));
    }

    /**
     * 手动更新工单状态（管理员，用于特殊情况）
     */
    @PutMapping("/{id}/status")
    public Result<WorkOrderVO> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String status = body.get("status");
        String remark = body.get("remark");
        return Result.success(workOrderService.updateStatusByAdmin(id, status, remark));
    }

    /**
     * 导出工单数据（管理员）
     */
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String faultType,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) String keyword) {
        
        LocalDateTime startTime = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime endTime = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        byte[] data = workOrderService.exportOrders(status, faultType, startTime, endTime, keyword);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
