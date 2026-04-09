package com.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.aspect.OperationLogAnnotation;
import com.repair.dto.*;
import com.repair.entity.*;
import com.repair.entity.enums.ImageType;
import com.repair.entity.enums.OrderStatus;
import com.repair.exception.BusinessException;
import com.repair.mapper.*;
import com.repair.security.SecurityUtils;
import com.repair.service.WorkOrderService;
import com.repair.vo.EvaluationVO;
import com.repair.vo.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 工单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderMapper workOrderMapper;
    private final UserMapper userMapper;
    private final OrderImageMapper orderImageMapper;
    private final OrderLogMapper orderLogMapper;
    private final EvaluationMapper evaluationMapper;

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "创建工单")
    public WorkOrderVO create(WorkOrderDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        User user = userMapper.selectById(userId);

        // 创建工单
        WorkOrder order = new WorkOrder();
        order.setOrderNo(generateOrderNo());
        order.setResidentId(userId);
        order.setFaultType(dto.getFaultType());
        order.setDescription(dto.getDescription());
        order.setStatus(OrderStatus.PENDING);

        workOrderMapper.insert(order);

        // 保存故障图片
        if (dto.getImageUrls() != null && !dto.getImageUrls().isEmpty()) {
            for (String imageUrl : dto.getImageUrls()) {
                OrderImage image = new OrderImage();
                image.setOrderId(order.getId());
                image.setImageUrl(imageUrl);
                image.setImageType(ImageType.FAULT);
                orderImageMapper.insert(image);
            }
        }

        // 记录状态日志
        saveOrderLog(order.getId(), null, OrderStatus.PENDING, userId, "创建工单");

        log.info("工单创建成功: orderNo={}, residentId={}", order.getOrderNo(), userId);

        return buildWorkOrderVO(order);
    }

    @Override
    public WorkOrderVO getById(Long id) {
        WorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }
        
        // 数据权限校验：管理员可查看所有，居民只能查看自己的，维修人员只能查看分配给自己的
        checkOrderAccessPermission(order);
        
        return buildWorkOrderVO(order);
    }

    @Override
    public WorkOrderVO getByOrderNo(String orderNo) {
        WorkOrder order = workOrderMapper.selectOne(
                new LambdaQueryWrapper<WorkOrder>().eq(WorkOrder::getOrderNo, orderNo)
        );
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }
        
        // 数据权限校验
        checkOrderAccessPermission(order);
        
        return buildWorkOrderVO(order);
    }
    
    /**
     * 检查当前用户是否有权限访问指定工单
     */
    private void checkOrderAccessPermission(WorkOrder order) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        // 管理员可以访问所有工单
        if (SecurityUtils.isAdmin()) {
            return;
        }
        
        // 居民只能访问自己创建的工单
        if (SecurityUtils.isResident()) {
            if (!currentUserId.equals(order.getResidentId())) {
                throw new BusinessException(BusinessException.PARAM_ERROR, "无权访问此工单");
            }
            return;
        }
        
        // 维修人员只能访问分配给自己的工单
        if (SecurityUtils.isTechnician()) {
            if (!currentUserId.equals(order.getTechnicianId())) {
                throw new BusinessException(BusinessException.PARAM_ERROR, "无权访问此工单");
            }
        }
    }

    @Override
    public IPage<WorkOrderVO> getMyOrders(int page, int size, OrderStatus status) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getResidentId, userId)
                .eq(status != null, WorkOrder::getStatus, status)
                .orderByDesc(WorkOrder::getCreatedAt);

        IPage<WorkOrder> orderPage = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        
        return orderPage.convert(this::buildWorkOrderVO);
    }

    @Override
    public IPage<WorkOrderVO> getAllOrders(int page, int size, OrderStatus status,
            String faultType, LocalDateTime startTime, LocalDateTime endTime, String keyword) {
        
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(status != null, WorkOrder::getStatus, status)
                .eq(StringUtils.hasText(faultType), WorkOrder::getFaultType, faultType)
                .ge(startTime != null, WorkOrder::getCreatedAt, startTime)
                .le(endTime != null, WorkOrder::getCreatedAt, endTime)
                .orderByDesc(WorkOrder::getCreatedAt);

        // 关键词搜索（工单号或姓名）- 使用参数化查询防止SQL注入
        if (StringUtils.hasText(keyword)) {
            // 先查询匹配的用户ID列表
            List<Long> matchedUserIds = userMapper.selectList(
                    new LambdaQueryWrapper<User>().like(User::getRealName, keyword)
            ).stream().map(User::getId).collect(Collectors.toList());
            
            wrapper.and(w -> {
                w.like(WorkOrder::getOrderNo, keyword);
                if (!matchedUserIds.isEmpty()) {
                    w.or().in(WorkOrder::getResidentId, matchedUserIds);
                }
            });
        }

        IPage<WorkOrder> orderPage = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        
        return orderPage.convert(this::buildWorkOrderVO);
    }

    @Override
    public IPage<WorkOrderVO> getTechnicianOrders(int page, int size, OrderStatus status) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getTechnicianId, userId)
                .eq(status != null, WorkOrder::getStatus, status)
                .orderByDesc(WorkOrder::getCreatedAt);

        IPage<WorkOrder> orderPage = workOrderMapper.selectPage(new Page<>(page, size), wrapper);
        
        return orderPage.convert(this::buildWorkOrderVO);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "派单")
    public WorkOrderVO assign(Long orderId, AssignOrderDTO dto) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        // 验证状态转换
        if (!order.getStatus().canTransitionTo(OrderStatus.ASSIGNED)) {
            throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                    "当前状态不允许派单");
        }

        // 验证维修人员
        User technician = userMapper.selectById(dto.getTechnicianId());
        if (technician == null || !technician.getRole().getCode().equals("TECHNICIAN")) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "维修人员不存在");
        }

        Long adminId = SecurityUtils.getCurrentUserId();
        OrderStatus fromStatus = order.getStatus();
        // 更新工单
        order.setTechnicianId(dto.getTechnicianId());
        order.setAdminId(adminId);
        order.setStatus(OrderStatus.ASSIGNED);
        order.setAssignedAt(LocalDateTime.now());
        order.setRejectReason(null);

        workOrderMapper.updateById(order);

        // 记录状态日志
        saveOrderLog(orderId, fromStatus, OrderStatus.ASSIGNED, adminId, 
                "派单给: " + technician.getRealName());

        log.info("工单派单成功: orderNo={}, technicianId={}", order.getOrderNo(), dto.getTechnicianId());

        return buildWorkOrderVO(order);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "批量派单")
    public List<WorkOrderVO> batchAssign(BatchAssignDTO dto) {
        // 验证维修人员
        User technician = userMapper.selectById(dto.getTechnicianId());
        if (technician == null || !technician.getRole().getCode().equals("TECHNICIAN")) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "维修人员不存在");
        }

        Long adminId = SecurityUtils.getCurrentUserId();
        LocalDateTime now = LocalDateTime.now();

        return dto.getOrderIds().stream().map(orderId -> {
            WorkOrder order = workOrderMapper.selectById(orderId);
            if (order == null) {
                throw new BusinessException(BusinessException.ORDER_NOT_FOUND, 
                        "工单不存在: " + orderId);
            }

            // 验证状态转换
            if (!order.getStatus().canTransitionTo(OrderStatus.ASSIGNED)) {
                throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                        "工单 " + order.getOrderNo() + " 当前状态不允许派单");
            }

            OrderStatus fromStatus = order.getStatus();

            order.setTechnicianId(dto.getTechnicianId());
            order.setAdminId(adminId);
            order.setStatus(OrderStatus.ASSIGNED);
            order.setAssignedAt(now);
            order.setRejectReason(null);

            workOrderMapper.updateById(order);

            saveOrderLog(orderId, fromStatus, OrderStatus.ASSIGNED, adminId, 
                    "批量派单给: " + technician.getRealName());

            return buildWorkOrderVO(order);
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "接单")
    public WorkOrderVO accept(Long orderId) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        Long userId = SecurityUtils.getCurrentUserId();

        // 验证是否是分配给当前用户的工单
        if (!userId.equals(order.getTechnicianId())) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无权操作此工单");
        }

        // 验证状态转换
        if (!order.getStatus().canTransitionTo(OrderStatus.IN_PROGRESS)) {
            throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                    "当前状态不允许接单");
        }

        OrderStatus fromStatus = order.getStatus();

        order.setStatus(OrderStatus.IN_PROGRESS);
        order.setAcceptedAt(LocalDateTime.now());

        workOrderMapper.updateById(order);

        saveOrderLog(orderId, fromStatus, OrderStatus.IN_PROGRESS, userId, "确认接单");

        log.info("工单接单成功: orderNo={}, technicianId={}", order.getOrderNo(), userId);

        return buildWorkOrderVO(order);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "拒绝接单")
    public WorkOrderVO reject(Long orderId, RejectOrderDTO dto) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        Long userId = SecurityUtils.getCurrentUserId();

        // 验证是否是分配给当前用户的工单
        if (!userId.equals(order.getTechnicianId())) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无权操作此工单");
        }

        // 验证状态转换（已派单 -> 待派单）
        if (!order.getStatus().canTransitionTo(OrderStatus.PENDING)) {
            throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                    "当前状态不允许拒绝");
        }

        OrderStatus fromStatus = order.getStatus();

        order.setStatus(OrderStatus.PENDING);
        order.setTechnicianId(null);
        order.setAdminId(null);
        order.setAssignedAt(null);
        order.setRejectReason(dto.getReason());

        workOrderMapper.updateById(order);

        saveOrderLog(orderId, fromStatus, OrderStatus.PENDING, userId, 
                "拒绝接单，理由: " + dto.getReason());

        log.info("工单拒绝接单: orderNo={}, reason={}", order.getOrderNo(), dto.getReason());

        return buildWorkOrderVO(order);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "完成工单")
    public WorkOrderVO complete(Long orderId, CompleteOrderDTO dto) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        Long userId = SecurityUtils.getCurrentUserId();

        // 验证是否是分配给当前用户的工单
        if (!userId.equals(order.getTechnicianId())) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无权操作此工单");
        }

        // 验证状态转换
        if (!order.getStatus().canTransitionTo(OrderStatus.COMPLETED)) {
            throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                    "当前状态不允许完成");
        }

        OrderStatus fromStatus = order.getStatus();

        order.setStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());

        workOrderMapper.updateById(order);

        // 保存完成图片
        for (String imageUrl : dto.getImageUrls()) {
            OrderImage image = new OrderImage();
            image.setOrderId(orderId);
            image.setImageUrl(imageUrl);
            image.setImageType(ImageType.COMPLETION);
            orderImageMapper.insert(image);
        }

        saveOrderLog(orderId, fromStatus, OrderStatus.COMPLETED, userId, "完成维修");

        log.info("工单完成: orderNo={}", order.getOrderNo());

        return buildWorkOrderVO(order);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "工单管理", action = "管理员更新状态")
    public WorkOrderVO updateStatusByAdmin(Long orderId, String status, String remark) {
        WorkOrder order = workOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(BusinessException.ORDER_NOT_FOUND, "工单不存在");
        }

        Long adminId = SecurityUtils.getCurrentUserId();
        OrderStatus fromStatus = order.getStatus();
        OrderStatus toStatus;
        
        try {
            toStatus = OrderStatus.valueOf(status);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "无效的状态值");
        }

        // 验证状态转换是否合法
        if (!fromStatus.canTransitionTo(toStatus)) {
            throw new BusinessException(BusinessException.INVALID_STATUS_TRANSITION, 
                    "不允许从 " + fromStatus.getDescription() + " 转换到 " + toStatus.getDescription());
        }

        // 更新状态
        order.setStatus(toStatus);
        
        // 根据新状态设置相应的时间字段
        LocalDateTime now = LocalDateTime.now();
        if (toStatus == OrderStatus.IN_PROGRESS && order.getAcceptedAt() == null) {
            order.setAcceptedAt(now);
        } else if (toStatus == OrderStatus.COMPLETED && order.getCompletedAt() == null) {
            order.setCompletedAt(now);
        }

        workOrderMapper.updateById(order);

        // 记录状态日志
        String logRemark = "管理员手动更新状态";
        if (remark != null && !remark.isEmpty()) {
            logRemark += "，原因: " + remark;
        }
        saveOrderLog(orderId, fromStatus, toStatus, adminId, logRemark);

        log.info("管理员更新工单状态: orderNo={}, from={}, to={}, remark={}", 
                order.getOrderNo(), fromStatus, toStatus, remark);

        return buildWorkOrderVO(order);
    }

    @Override
    public byte[] exportOrders(OrderStatus status, String faultType,
            LocalDateTime startTime, LocalDateTime endTime, String keyword) {
        
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<WorkOrder>()
                .eq(status != null, WorkOrder::getStatus, status)
                .eq(StringUtils.hasText(faultType), WorkOrder::getFaultType, faultType)
                .ge(startTime != null, WorkOrder::getCreatedAt, startTime)
                .le(endTime != null, WorkOrder::getCreatedAt, endTime)
                .orderByDesc(WorkOrder::getCreatedAt);

        // 关键词搜索 - 使用参数化查询防止SQL注入
        if (StringUtils.hasText(keyword)) {
            List<Long> matchedUserIds = userMapper.selectList(
                    new LambdaQueryWrapper<User>().like(User::getRealName, keyword)
            ).stream().map(User::getId).collect(Collectors.toList());
            
            wrapper.and(w -> {
                w.like(WorkOrder::getOrderNo, keyword);
                if (!matchedUserIds.isEmpty()) {
                    w.or().in(WorkOrder::getResidentId, matchedUserIds);
                }
            });
        }

        List<WorkOrder> orders = workOrderMapper.selectList(wrapper);

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("工单列表");

            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {"工单号", "故障类型", "故障描述", "报修人", "联系电话", "地址", 
                    "状态", "维修人员", "创建时间", "完成时间"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            int rowNum = 1;
            for (WorkOrder order : orders) {
                Row row = sheet.createRow(rowNum++);
                User resident = userMapper.selectById(order.getResidentId());
                User technician = order.getTechnicianId() != null ? 
                        userMapper.selectById(order.getTechnicianId()) : null;

                row.createCell(0).setCellValue(order.getOrderNo());
                row.createCell(1).setCellValue(order.getFaultType());
                row.createCell(2).setCellValue(order.getDescription());
                row.createCell(3).setCellValue(resident != null ? resident.getRealName() : "");
                row.createCell(4).setCellValue(resident != null ? resident.getPhone() : "");
                row.createCell(5).setCellValue(resident != null ? resident.getAddress() : "");
                row.createCell(6).setCellValue(order.getStatus().getDescription());
                row.createCell(7).setCellValue(technician != null ? technician.getRealName() : "");
                row.createCell(8).setCellValue(order.getCreatedAt() != null ? 
                        order.getCreatedAt().format(formatter) : "");
                row.createCell(9).setCellValue(order.getCompletedAt() != null ? 
                        order.getCompletedAt().format(formatter) : "");
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            log.error("导出工单失败", e);
            throw new BusinessException(BusinessException.OPERATION_FAILED, "导出失败");
        }
    }

    /**
     * 生成唯一工单号
     */
    private String generateOrderNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
        return "WO" + dateStr + uuid;
    }

    /**
     * 记录工单状态日志
     */
    private void saveOrderLog(Long orderId, OrderStatus fromStatus, OrderStatus toStatus, 
            Long operatorId, String remark) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        orderLogMapper.insert(log);
    }

    /**
     * 构建工单视图对象
     */
    private WorkOrderVO buildWorkOrderVO(WorkOrder order) {
        WorkOrderVO vo = WorkOrderVO.fromEntity(order);

        // 填充居民信息
        User resident = userMapper.selectById(order.getResidentId());
        if (resident != null) {
            vo.setResidentName(resident.getRealName());
            vo.setResidentPhone(resident.getPhone());
            vo.setResidentAddress(resident.getAddress());
        }

        // 填充维修人员信息
        if (order.getTechnicianId() != null) {
            User technician = userMapper.selectById(order.getTechnicianId());
            if (technician != null) {
                vo.setTechnicianName(technician.getRealName());
                vo.setTechnicianPhone(technician.getPhone());
            }
        }

        // 填充管理员信息
        if (order.getAdminId() != null) {
            User admin = userMapper.selectById(order.getAdminId());
            if (admin != null) {
                vo.setAdminName(admin.getRealName());
            }
        }

        // 填充图片列表
        List<OrderImage> images = orderImageMapper.selectList(
                new LambdaQueryWrapper<OrderImage>().eq(OrderImage::getOrderId, order.getId())
        );
        vo.setImages(images);

        // 填充评价信息
        Evaluation evaluation = evaluationMapper.selectOne(
                new LambdaQueryWrapper<Evaluation>().eq(Evaluation::getOrderId, order.getId())
        );
        if (evaluation != null) {
            vo.setEvaluation(EvaluationVO.fromEntity(evaluation));
        }

        return vo;
    }

    @Override
    public long countByStatus(OrderStatus status) {
        LambdaQueryWrapper<WorkOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(WorkOrder::getStatus, status);
        }
        return workOrderMapper.selectCount(wrapper);
    }
}
