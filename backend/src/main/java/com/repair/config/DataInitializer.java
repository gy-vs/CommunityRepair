package com.repair.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.repair.entity.*;
import com.repair.entity.enums.ImageType;
import com.repair.entity.enums.OrderStatus;
import com.repair.entity.enums.Role;
import com.repair.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 数据初始化器
 * 在应用启动时检查并创建测试数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final WorkOrderMapper workOrderMapper;
    private final OrderImageMapper orderImageMapper;
    private final EvaluationMapper evaluationMapper;
    private final OrderLogMapper orderLogMapper;
    private final AnnouncementMapper announcementMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${file.storage.local.path:./uploads}")
    private String uploadPath;

    // 存储创建的用户ID
    private final Map<String, Long> userIds = new HashMap<>();

    @Override
    public void run(String... args) {
        initTestAccounts();
        initSampleImages();
        initWorkOrders();
        initAnnouncements();
    }

    private void initTestAccounts() {
        // 管理员
        createUserIfNotExists("admin", "admin123", "13800000001", "系统管理员", null, Role.ADMIN, null);
        
        // 维修人员 - 带技能
        createUserIfNotExists("zhangshifu", "tech123", "13900001001", "张建国", null, Role.TECHNICIAN, 
            "[\"ELECTRICAL\",\"PLUMBING\"]");
        createUserIfNotExists("lishifu", "tech123", "13900001002", "李明华", null, Role.TECHNICIAN, 
            "[\"DOOR_WINDOW\",\"CONSTRUCTION\"]");
        createUserIfNotExists("wangshifu", "tech123", "13900001003", "王大力", null, Role.TECHNICIAN, 
            "[\"APPLIANCE\",\"ELECTRICAL\"]");
        createUserIfNotExists("zhaoshifu", "tech123", "13900001004", "赵志强", null, Role.TECHNICIAN, 
            "[\"PLUMBING\",\"CONSTRUCTION\"]");
        createUserIfNotExists("liushifu", "tech123", "13900001005", "刘德明", null, Role.TECHNICIAN, 
            "[\"ELECTRICAL\",\"APPLIANCE\",\"OTHER\"]");

        // 居民用户
        createUserIfNotExists("wangwei", "user123", "13800001001", "王伟", "阳光小区A栋1单元101室", Role.RESIDENT, null);
        createUserIfNotExists("lina", "user123", "13800001002", "李娜", "阳光小区A栋2单元305室", Role.RESIDENT, null);
        createUserIfNotExists("zhangmin", "user123", "13800001003", "张敏", "阳光小区B栋1单元202室", Role.RESIDENT, null);
        createUserIfNotExists("liuyang", "user123", "13800001004", "刘洋", "阳光小区B栋3单元501室", Role.RESIDENT, null);
        createUserIfNotExists("chenxia", "user123", "13800001005", "陈霞", "阳光小区C栋2单元403室", Role.RESIDENT, null);
        createUserIfNotExists("zhoujun", "user123", "13800001006", "周军", "阳光小区C栋1单元102室", Role.RESIDENT, null);
        createUserIfNotExists("wulan", "user123", "13800001007", "吴兰", "阳光小区D栋2单元601室", Role.RESIDENT, null);
        createUserIfNotExists("sunli", "user123", "13800001008", "孙丽", "阳光小区D栋3单元304室", Role.RESIDENT, null);

        log.info("测试账号初始化完成");
    }

    private void createUserIfNotExists(String username, String password, String phone, 
            String realName, String address, Role role, String skills) {
        Long count = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (count > 0) {
            User existing = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
            );
            userIds.put(username, existing.getId());
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setPhone(phone);
        user.setRealName(realName);
        user.setAddress(address);
        user.setRole(role);
        user.setSkills(skills);
        user.setStatus(1);
        userMapper.insert(user);
        userIds.put(username, user.getId());
        log.info("创建用户: {} ({})", realName, role.getDescription());
    }

    private void initSampleImages() {
        // 创建上传目录和示例图片
        try {
            Path sampleDir = Paths.get(uploadPath, "sample");
            Files.createDirectories(sampleDir);
            
            // 生成简单的占位图片（1x1像素的彩色PNG）
            createPlaceholderImage(sampleDir.resolve("fault_electrical.png"), 0xFF4444); // 红色
            createPlaceholderImage(sampleDir.resolve("fault_plumbing.png"), 0x4444FF);   // 蓝色
            createPlaceholderImage(sampleDir.resolve("fault_door.png"), 0x44AA44);       // 绿色
            createPlaceholderImage(sampleDir.resolve("fault_appliance.png"), 0xFFAA00);  // 橙色
            createPlaceholderImage(sampleDir.resolve("completion.png"), 0x00AA00);       // 深绿色
            
            log.info("示例图片目录创建完成: {}", sampleDir);
        } catch (IOException e) {
            log.warn("创建示例图片目录失败: {}", e.getMessage());
        }
    }

    private void createPlaceholderImage(Path path, int color) {
        if (Files.exists(path)) return;
        
        try {
            // 创建一个简单的100x100像素PNG图片
            int width = 100;
            int height = 100;
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                width, height, java.awt.image.BufferedImage.TYPE_INT_RGB);
            
            java.awt.Graphics2D g2d = image.createGraphics();
            g2d.setColor(new java.awt.Color(color));
            g2d.fillRect(0, 0, width, height);
            g2d.setColor(java.awt.Color.WHITE);
            g2d.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 12));
            g2d.drawString("SAMPLE", 25, 55);
            g2d.dispose();
            
            javax.imageio.ImageIO.write(image, "PNG", path.toFile());
        } catch (IOException e) {
            log.warn("创建占位图片失败: {}", e.getMessage());
        }
    }

    private void initWorkOrders() {
        // 检查是否已有工单数据
        if (workOrderMapper.selectCount(null) > 0) {
            log.info("工单数据已存在，跳过初始化");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        
        // 工单1: 已完成 - 水电维修（有评价）
        createOrder("WO20260201001", "wangwei", "zhangshifu", "admin",
            "水电维修", "厨房水龙头漏水严重，已经持续一周了，地面经常有积水",
            OrderStatus.COMPLETED,
            now.minusDays(10), now.minusDays(9), now.minusDays(9), now.minusDays(8),
            "/api/files/sample/fault_plumbing.png", "/api/files/sample/completion.png",
            5, "张师傅服务态度很好，维修很专业，水龙头修好了，非常满意！");

        // 工单2: 已完成 - 门窗维修（有评价）
        createOrder("WO20260201002", "lina", "lishifu", "admin",
            "门窗维修", "卧室窗户关不严，冬天漏风很冷",
            OrderStatus.COMPLETED,
            now.minusDays(8), now.minusDays(7), now.minusDays(7), now.minusDays(6),
            "/api/files/sample/fault_door.png", "/api/files/sample/completion.png",
            4, "维修速度快，窗户现在关得很紧了，就是来的时候稍微晚了点");

        // 工单3: 已完成 - 电器维修（有评价）
        createOrder("WO20260202001", "zhangmin", "wangshifu", "admin",
            "电器维修", "空调不制热，开机后只吹冷风",
            OrderStatus.COMPLETED,
            now.minusDays(7), now.minusDays(6), now.minusDays(6), now.minusDays(5),
            "/api/files/sample/fault_appliance.png", "/api/files/sample/completion.png",
            5, "王师傅技术过硬，很快就找到问题并修好了，空调现在制热正常");

        // 工单4: 已完成 - 管道维修（有评价）
        createOrder("WO20260203001", "liuyang", "zhaoshifu", "admin",
            "管道维修", "卫生间下水道堵塞，水排不下去",
            OrderStatus.COMPLETED,
            now.minusDays(6), now.minusDays(5), now.minusDays(5), now.minusDays(4),
            "/api/files/sample/fault_plumbing.png", "/api/files/sample/completion.png",
            5, "赵师傅很专业，疏通得很彻底，还教我平时怎么预防堵塞");

        // 工单5: 已完成 - 水电维修（有评价）
        createOrder("WO20260204001", "chenxia", "liushifu", "admin",
            "水电维修", "客厅灯不亮了，换了灯泡也没用",
            OrderStatus.COMPLETED,
            now.minusDays(5), now.minusDays(4), now.minusDays(4), now.minusDays(3),
            "/api/files/sample/fault_electrical.png", "/api/files/sample/completion.png",
            4, "刘师傅检查后发现是线路问题，修好了，服务不错");

        // 工单6: 维修中
        createOrder("WO20260210001", "zhoujun", "zhangshifu", "admin",
            "水电维修", "热水器不出热水，显示屏也不亮",
            OrderStatus.IN_PROGRESS,
            now.minusDays(2), now.minusDays(1), now.minusHours(12), null,
            "/api/files/sample/fault_appliance.png", null,
            null, null);

        // 工单7: 维修中
        createOrder("WO20260210002", "wulan", "lishifu", "admin",
            "门窗维修", "入户门锁坏了，钥匙转不动",
            OrderStatus.IN_PROGRESS,
            now.minusDays(2), now.minusDays(1), now.minusHours(6), null,
            "/api/files/sample/fault_door.png", null,
            null, null);

        // 工单8: 已派单
        createOrder("WO20260211001", "sunli", "wangshifu", "admin",
            "电器维修", "洗衣机脱水时噪音很大，震动厉害",
            OrderStatus.ASSIGNED,
            now.minusDays(1), now.minusHours(18), null, null,
            "/api/files/sample/fault_appliance.png", null,
            null, null);

        // 工单9: 已派单
        createOrder("WO20260211002", "wangwei", "zhaoshifu", "admin",
            "管道维修", "厨房下水管漏水，橱柜里面都湿了",
            OrderStatus.ASSIGNED,
            now.minusDays(1), now.minusHours(12), null, null,
            "/api/files/sample/fault_plumbing.png", null,
            null, null);

        // 工单10: 待派单
        createOrder("WO20260212001", "lina", null, null,
            "土建维修", "阳台墙面有裂缝，担心会渗水",
            OrderStatus.PENDING,
            now.minusHours(8), null, null, null,
            "/api/files/sample/fault_door.png", null,
            null, null);

        // 工单11: 待派单
        createOrder("WO20260212002", "zhangmin", null, null,
            "水电维修", "卫生间插座没电，影响使用电吹风",
            OrderStatus.PENDING,
            now.minusHours(6), null, null, null,
            "/api/files/sample/fault_electrical.png", null,
            null, null);

        // 工单12: 待派单
        createOrder("WO20260212003", "liuyang", null, null,
            "电器维修", "冰箱制冷效果差，食物容易坏",
            OrderStatus.PENDING,
            now.minusHours(4), null, null, null,
            "/api/files/sample/fault_appliance.png", null,
            null, null);

        // 工单13: 待派单
        createOrder("WO20260212004", "chenxia", null, null,
            "门窗维修", "纱窗破了个大洞，蚊虫容易进来",
            OrderStatus.PENDING,
            now.minusHours(2), null, null, null,
            "/api/files/sample/fault_door.png", null,
            null, null);

        // 工单14: 已完成（较早的订单，有评价）
        createOrder("WO20260115001", "zhoujun", "liushifu", "admin",
            "其他", "门铃坏了，按了没声音",
            OrderStatus.COMPLETED,
            now.minusDays(28), now.minusDays(27), now.minusDays(27), now.minusDays(26),
            "/api/files/sample/fault_electrical.png", "/api/files/sample/completion.png",
            3, "修好了，但是等了比较久才来");

        // 工单15: 已完成（有评价）
        createOrder("WO20260120001", "wulan", "zhangshifu", "admin",
            "水电维修", "马桶水箱一直流水，浪费水",
            OrderStatus.COMPLETED,
            now.minusDays(23), now.minusDays(22), now.minusDays(22), now.minusDays(21),
            "/api/files/sample/fault_plumbing.png", "/api/files/sample/completion.png",
            5, "张师傅很细心，不仅修好了还检查了其他地方，非常负责");

        log.info("工单数据初始化完成，共创建15个工单");
    }

    private void createOrder(String orderNo, String residentUsername, String technicianUsername,
            String adminUsername, String faultType, String description, OrderStatus status,
            LocalDateTime createdAt, LocalDateTime assignedAt, LocalDateTime acceptedAt, 
            LocalDateTime completedAt, String faultImageUrl, String completionImageUrl,
            Integer rating, String evaluationContent) {
        
        Long residentId = userIds.get(residentUsername);
        Long technicianId = technicianUsername != null ? userIds.get(technicianUsername) : null;
        Long adminId = adminUsername != null ? userIds.get(adminUsername) : null;

        if (residentId == null) {
            log.warn("居民用户不存在: {}", residentUsername);
            return;
        }

        // 创建工单
        WorkOrder order = new WorkOrder();
        order.setOrderNo(orderNo);
        order.setResidentId(residentId);
        order.setTechnicianId(technicianId);
        order.setAdminId(adminId);
        order.setFaultType(faultType);
        order.setDescription(description);
        order.setStatus(status);
        order.setAssignedAt(assignedAt);
        order.setAcceptedAt(acceptedAt);
        order.setCompletedAt(completedAt);
        order.setCreatedAt(createdAt);
        workOrderMapper.insert(order);

        // 创建故障图片
        if (faultImageUrl != null) {
            OrderImage faultImage = new OrderImage();
            faultImage.setOrderId(order.getId());
            faultImage.setImageUrl(faultImageUrl);
            faultImage.setImageType(ImageType.FAULT);
            orderImageMapper.insert(faultImage);
        }

        // 创建完成图片
        if (completionImageUrl != null) {
            OrderImage completionImage = new OrderImage();
            completionImage.setOrderId(order.getId());
            completionImage.setImageUrl(completionImageUrl);
            completionImage.setImageType(ImageType.COMPLETION);
            orderImageMapper.insert(completionImage);
        }

        // 创建评价
        if (rating != null && technicianId != null) {
            Evaluation evaluation = new Evaluation();
            evaluation.setOrderId(order.getId());
            evaluation.setResidentId(residentId);
            evaluation.setTechnicianId(technicianId);
            evaluation.setRating(rating);
            evaluation.setContent(evaluationContent);
            evaluationMapper.insert(evaluation);
        }

        // 创建状态日志
        saveOrderLog(order.getId(), null, OrderStatus.PENDING, residentId, "创建工单", createdAt);
        if (assignedAt != null && adminId != null) {
            User tech = technicianId != null ? userMapper.selectById(technicianId) : null;
            String techName = tech != null ? tech.getRealName() : "";
            saveOrderLog(order.getId(), OrderStatus.PENDING, OrderStatus.ASSIGNED, adminId, 
                "派单给: " + techName, assignedAt);
        }
        if (acceptedAt != null && technicianId != null) {
            saveOrderLog(order.getId(), OrderStatus.ASSIGNED, OrderStatus.IN_PROGRESS, 
                technicianId, "确认接单", acceptedAt);
        }
        if (completedAt != null && technicianId != null) {
            saveOrderLog(order.getId(), OrderStatus.IN_PROGRESS, OrderStatus.COMPLETED, 
                technicianId, "完成维修", completedAt);
        }
    }

    private void saveOrderLog(Long orderId, OrderStatus fromStatus, OrderStatus toStatus,
            Long operatorId, String remark, LocalDateTime createdAt) {
        OrderLog log = new OrderLog();
        log.setOrderId(orderId);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        log.setCreatedAt(createdAt);
        orderLogMapper.insert(log);
    }

    private void initAnnouncements() {
        if (announcementMapper.selectCount(null) > 0) {
            log.info("公告数据已存在，跳过初始化");
            return;
        }

        Long adminId = userIds.get("admin");
        if (adminId == null) return;

        LocalDateTime now = LocalDateTime.now();

        createAnnouncement(adminId, "关于春节期间报修服务安排的通知",
            "尊敬的各位居民：\n\n春节期间（2月10日-2月17日），物业报修服务正常运行。如遇紧急情况，请拨打24小时服务热线：400-123-4567。\n\n祝大家新春快乐，阖家幸福！\n\n物业服务中心",
            now.minusDays(10));

        createAnnouncement(adminId, "小区电梯维护保养通知",
            "各位居民：\n\n为确保电梯安全运行，定于本周一至周三（2月3日-5日）对各栋电梯进行年度维护保养。维护期间电梯将暂停使用约2小时，请大家合理安排出行时间。\n\n具体时间安排：\nA栋：2月3日 9:00-11:00\nB栋：2月3日 14:00-16:00\nC栋：2月4日 9:00-11:00\nD栋：2月4日 14:00-16:00\n\n感谢您的理解与配合！\n\n物业服务中心",
            now.minusDays(8));

        createAnnouncement(adminId, "小区水电检修通知",
            "各位居民：\n\n定于本周六（2月15日）上午9:00-12:00进行小区供水管道检修，届时可能会出现短暂停水，请大家提前做好储水准备。\n\n给您带来的不便，敬请谅解！\n\n物业服务中心",
            now.minusDays(5));

        createAnnouncement(adminId, "关于规范报修流程的温馨提示",
            "尊敬的各位居民：\n\n为提高报修效率，请在提交报修时注意以下事项：\n\n1. 准确选择故障类型，便于我们安排专业维修人员\n2. 详细描述故障情况，包括发生时间、具体位置等\n3. 上传清晰的故障照片，帮助维修人员提前了解情况\n4. 保持手机畅通，以便维修人员联系确认上门时间\n\n感谢您的配合！\n\n物业服务中心",
            now.minusDays(3));

        createAnnouncement(adminId, "报修系统升级完成公告",
            "各位居民：\n\n社区报修系统已完成升级，新增以下功能：\n1. 支持上传故障图片\n2. 可实时查看维修进度\n3. 维修完成后可进行评价\n\n欢迎大家使用并提出宝贵意见！\n\n物业服务中心",
            now.minusDays(1));

        log.info("公告数据初始化完成，共创建5条公告");
    }

    private void createAnnouncement(Long publisherId, String title, String content, LocalDateTime createdAt) {
        Announcement announcement = new Announcement();
        announcement.setPublisherId(publisherId);
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setCreatedAt(createdAt);
        announcementMapper.insert(announcement);
    }
}
